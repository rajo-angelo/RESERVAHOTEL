package service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Set;

import dao.PhotoDao;
import exception.PhotoException;
import model.Chambre;
import model.Hotel;
import model.Photo;
import util.Config;

public class PhotoService {
	
    private static final Set<String> TYPES_AUTORISES =
            Set.of("image/jpeg", "image/png", "image/webp");
    
    
	private final PhotoDao photodao = new PhotoDao();
	
    private Path dossier() throws IOException {
        Path d = Paths.get(Config.get("uploads.dir")).toAbsolutePath().normalize();
        Files.createDirectories(d);
        return d;
    }

	public ArrayList<Photo> tousPhotosDansHotel(Hotel hotel){
        ArrayList<Chambre> chambres = hotel.getChambres();
    	ArrayList<Photo> photos = new ArrayList<>();
    	if(hotel.getPhotos() != null) photos = hotel.getPhotos();
        
        if(chambres != null && !chambres.isEmpty() ) {
        	for(Chambre c : chambres) {
        		System.out.println("Boucle pour le photo de chambre");
        		if( photos != null && c.getPhotos()!= null) {
        			photos.addAll(c.getPhotos());
        			System.out.println("Misy sary "+ photos.size());
        		}
        		else if (c.getPhotos()!= null) { 			
        			photos = c.getPhotos();
        			System.out.println("Tsy misy sary " + photos.size());
        		}
        	}
        }       
        return photos;
	}

	public Photo trouver_un_photo_hotel(int photoId, int hotelId) throws PhotoException, SQLException {	
		return photodao.trouverPhotoHotel(photoId, hotelId);
	}
	
	
	public Photo trouver_un_photo_chambre(int IdPhoto, int IdChambre) throws PhotoException, SQLException {	
		return photodao.trouverPhotoChambre(IdPhoto, IdChambre);
	}

	public void ajouter(Photo photo) throws SQLException {
		photo.setEstPrincipale(!yaPrincipale(photo));
		photodao.ajouter(photo);	
	}
	
	public boolean yaPrincipale(Photo photo) throws SQLException {
		return photodao.yaPrincipale(photo);
	}
	
	public void definir_photo_principale(Photo photo) throws SQLException {
		photodao.definirPrincipale(photo);
	}
	
	public Photo trouver(Photo photo) throws PhotoException, SQLException {
		return photodao.trouverParId(photo.getId());
	}

	public void supprimer(Photo photo) throws SQLException, IOException, PhotoException {
		photodao.supprimer(photo);
		
        Path dossier = dossier();
        Path fichier = dossier.resolve(photo.getChemin()).normalize();
        System.out.println(fichier);
        if (fichier.startsWith(dossier)) {
            Files.deleteIfExists(fichier);
        }
        
//         Si c'était la principale, une autre photo prend sa place
      if (photo.isEstPrincipale()) {
    	  promouvoirPremiere(photo);
      }
	}
	
	public void promouvoirPremiere(Photo photo) throws PhotoException, SQLException {
		photodao.proumovoirprincipale(photo);
	}
}
