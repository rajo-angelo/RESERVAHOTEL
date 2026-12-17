package servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Photo;
import service.PhotoService;
import util.Config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;

import dao.PhotoDao;
import exception.PhotoException;
import util.Config;
/**
 * Servlet implementation class PhotoServlet
 */
@WebServlet("/photo")
public class PhotoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final PhotoDao photodao = new PhotoDao();
	private final PhotoService photoservice = new PhotoService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public PhotoServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		
		String idStr = request.getParameter("idPhoto");
		System.out.println("DANS SERVLET PHOTO D'ID "+ idStr);
		String erreur;
		int idPhoto = Integer.parseInt(idStr);
		Photo photo = new Photo();
		try {
			photo.setId(idPhoto);
			photo = photoservice.trouver(photo);
		} catch (PhotoException | SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		}
		
		
		if(photo == null) {
			erreur = "photo introuvable";
			return;
		}
		
		Path dossier =  Paths.get(Config.get("uploads.dir")).toAbsolutePath().normalize();
        Files.createDirectories(dossier);
        Path fichier = dossier.resolve(photo.getChemin()).normalize();
        
        if(!fichier.startsWith(dossier) || !Files.exists(fichier) || Files.isDirectory(fichier)) {
        	response.sendError(HttpServletResponse.SC_NOT_FOUND);
        	return;
        }
        
        String contentType = Files.probeContentType(fichier);
        if(contentType == null) {
        	contentType = "application/octet-stream";
        }
        
        response.setContentType(contentType);
        response.setContentLengthLong(Files.size(fichier));
        
        Files.copy(fichier, response.getOutputStream());
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
