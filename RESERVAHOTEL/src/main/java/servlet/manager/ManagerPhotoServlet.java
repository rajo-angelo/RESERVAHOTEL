package servlet.manager;


import dao.ChambreDao;
import dao.HotelDao;
import dao.PhotoDao;
import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.PhotoException;
import exception.UtilisateurException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Chambre;
import model.Hotel;
import model.Manager;
import model.Photo;
import model.Utilisateur;
import service.HotelService;
import util.Config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.*;
import java.util.regex.*;

@WebServlet("/manager/photos/*")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,      // au-delà de 1 Mo, le fichier est mis sur disque
    maxFileSize = 2 * 1024 * 1024,        // 2 Mo maximum par image
    maxRequestSize = 12 * 1024 * 1024     // 12 Mo maximum pour tout l'envoi
)

public class ManagerPhotoServlet extends HttpServlet {

    private static final Set<String> TYPES_AUTORISES =
            Set.of("image/jpeg", "image/png", "image/webp");
    private static final Pattern ACTION = Pattern.compile("^/(\\d{1,9})/(delete|main)$");


    private final ChambreDao chambreDao = new ChambreDao();
    private final PhotoDao photoDAO = new PhotoDao();
    private final HotelService hotelservice = new HotelService();

    // ---------- GET : afficher la page ----------
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
//            Hotel hotel = hotelDAO.findByManagerId(utilisateur(req).getId());
        	Hotel hotel = monHotel(req);
            if (hotel == null) {
                resp.sendRedirect(req.getContextPath() + "/manager/hotel");
                return;
            }
            afficher(req, resp, hotel, null);
        } catch (SQLException | PhotoException | UtilisateurException | ChambreException | HotelException | ManagerException e) {
            throw new ServletException(e);
        }
    }

    // ---------- POST : envoyer, supprimer, définir principale ----------
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        try {
            Hotel hotel = monHotel(req);
            if (hotel == null) {
                resp.sendRedirect(req.getContextPath() + "/manager/hotel");
                return;
            }

            if ("/upload".equals(path)) {
                envoyer(req, resp, hotel);
                return;
            }

            Matcher m = (path == null) ? null : ACTION.matcher(path);
            if (m != null && m.matches()) {
                int photoId = Integer.parseInt(m.group(1));

                // Sécurité : la photo doit appartenir à l'hôtel de ce manager
                Photo photo = photoDAO.trouverPhotoHotel(photoId, hotel.getId());
                if (photo == null) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }

                if (m.group(2).equals("delete")) {
                    supprimer(photo);
                    redirection(req, resp, "Photo supprimée.");
                } else {
                    photoDAO.definirPrincipale(photo);
                    redirection(req, resp, "Photo principale mise à jour.");
                }
                return;
            }
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (SQLException | PhotoException | UtilisateurException | ChambreException | HotelException | ManagerException e) {
            throw new ServletException(e);
        }
    }

    // ---------- Envoi de fichiers ----------
    private void envoyer(HttpServletRequest req, HttpServletResponse resp, Hotel hotel)
            throws ServletException, IOException, SQLException, PhotoException, UtilisateurException, ChambreException, HotelException, ManagerException {
    
        // 1. Lire les fichiers (échoue si un fichier dépasse la taille autorisée)
        Collection<Part> parts;
        try {
            parts = req.getParts();
        } catch (IllegalStateException e) {
            afficher(req, resp, hotel, "Un fichier dépasse la taille autorisée (2 Mo par image).");
            return;
        }

    
        // 2. La photo est pour l'hôtel ou pour une chambre ?
        Integer idChambre = null;
        String chambreParam = req.getParameter("idChambre");
        if (chambreParam != null && !chambreParam.isBlank()) {
            try {
                idChambre = Integer.valueOf(chambreParam.trim());
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            Chambre chambre;
			try {
				chambre = chambreDao.trouverParIdDetail(idChambre);
	            if (chambre == null || chambre.getHotel().getId() != hotel.getId()) {
	                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
	                return;
	            }
			} catch (SQLException | UtilisateurException | ChambreException | HotelException | ManagerException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

        }
        Integer idHotel = (idChambre == null) ? hotel.getId() : null;

        System.out.println("3");
        // 3. Traiter chaque fichier
        Path dossier = dossier();
        int ajoutees = 0;
        List<String> erreurs = new ArrayList<>();

        for (Part part : parts) {
            if (!"photos".equals(part.getName()) || part.getSize() == 0) continue;
            String nomOriginal = part.getSubmittedFileName();
            try {
                String ext = detecterExtension(part);
                Path cible = dossier.resolve(UUID.randomUUID() + "." + ext);

                try (InputStream in = part.getInputStream()) {
                    Files.copy(in, cible);
                }
                try {
//                    boolean premiere = photoDAO.compter(idHotel, idChambre) == 0;
                	boolean premiere = false;
                    Photo photo = new Photo(idHotel, idChambre, cible.getFileName().toString(), premiere);
                    photoDAO.ajouter(photo);
                    ajoutees++;
                } catch (PhotoException | SQLException e) {
                    Files.deleteIfExists(cible);   // pas de fichier orphelin
                    throw e;
                }
            } catch (PhotoException e) {
                erreurs.add(nomOriginal + " : " + e.getMessage());
            }
        }
        
        System.out.println("4");
        // 4. Résultat
        if (!erreurs.isEmpty()) {
            afficher(req, resp, hotel, String.join(" ", erreurs));
        } else if (ajoutees == 0) {
            afficher(req, resp, hotel, "Aucun fichier reçu.");
        } else {
            redirection(req, resp, ajoutees + " photo(s) ajoutée(s).");
        }
    }

    // Vérifie le type réellement envoyé, pas seulement ce que le navigateur annonce
    private String detecterExtension(Part part) throws IOException, PhotoException {
        if (!TYPES_AUTORISES.contains(part.getContentType())) {
            throw new PhotoException("Format non autorisé (JPG, PNG ou WebP).");
        }
        byte[] b;
        try (InputStream in = part.getInputStream()) {
            b = in.readNBytes(12);
        }
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF)
            return "jpg";
        if (b.length >= 4 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G')
            return "png";
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P')
            return "webp";
        throw new PhotoException("Le fichier n'est pas une vraie image.");
    }

    // Supprime la ligne en base ET le fichier sur le disque
    private void supprimer(Photo photo) throws IOException, SQLException {
        photoDAO.supprimer(photo);

        Path dossier = dossier();
        Path fichier = dossier.resolve(photo.getChemin()).normalize();
        if (fichier.startsWith(dossier)) {
            Files.deleteIfExists(fichier);
        }
        // Si c'était la principale, une autre photo prend sa place
//        if (photo.isEstPrincipale()) {
//            photoDAO.promouvoirPremiere(photo.getIdHotel(), photo.getIdChambre()));
//        }
    }

    // ---------- Petites méthodes utiles ----------
    private void afficher(HttpServletRequest req, HttpServletResponse resp, Hotel hotel, String erreur)
            throws ServletException, IOException, SQLException, PhotoException, UtilisateurException, ChambreException, HotelException, ManagerException {
        req.setAttribute("photos", photoDAO.photosDeHotel(hotel.getId()));
        req.setAttribute("chambres", chambreDao.listeChambresEnDetailParIdHotel(hotel.getId()));
        if (erreur != null) req.setAttribute("erreur", erreur);
        req.getRequestDispatcher("/WEB-INF/views/manager/photos.jsp").forward(req, resp);
    }

    private void redirection(HttpServletRequest req, HttpServletResponse resp, String message)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + "/manager/photos?msg="
                + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }

    private Path dossier() throws IOException {
        Path d = Paths.get(Config.get("uploads.dir")).toAbsolutePath().normalize();
        Files.createDirectories(d);
        return d;
    }

    private Utilisateur utilisateur(HttpServletRequest req) {
        return (Utilisateur) req.getSession().getAttribute("utilisateur");
    }
    
    private Hotel monHotel(HttpServletRequest request) throws ServletException  {
    	Hotel hotel = new Hotel();
    	Manager manager = new Manager();
    	try {
			manager.setId(utilisateur(request).getId());
	    	hotel.setManager(manager);
	    	return	hotelservice.trouver(hotel);
		} catch (UtilisateurException |HotelException | SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		}

    }
}