package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;


import config.ConnexionBd;
import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.PhotoException;
import exception.UtilisateurException;
import model.Chambre;
import model.Hotel;
import model.Photo;
import model.Reservation;
import model.Utilisateur;

public class HotelDao {
	
	public ArrayList<Hotel> tousHotel() throws SQLException, UtilisateurException, HotelException{
		ArrayList<Hotel> liste = new ArrayList<>();
		Hotel hotel = new Hotel();
		String sql = creationRequette(hotel,"selection");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"selection");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				hotel = remplireHotel(res);
				liste.add(hotel);
			}
		}
		
		return liste;
	}
	
	public int nombreTotalHotel() throws SQLException {
		String sql = "SELECT COUNT(*) AS total FROM hotels";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				return res.getInt("total");
			}
		}
		
		return 0;
	}
	
	public int compterHotel(Hotel hotel) throws SQLException {
		String sql = creationRequette(hotel,"compter");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel, "compter");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				return res.getInt("total");
			}
		}
		
		return 0;
	}
	
	
	public ArrayList<Hotel> tousHotelEnDetail() throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException{
		ArrayList<Hotel> liste = new ArrayList<>();
		Hotel hotel = new Hotel();
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		
		String sql = creationRequette(hotel,"selection");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"selection");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				hotel = remplireHotel(res);
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				chambre.setHotel(hotel);
				ArrayList<Chambre> chambres = chambredao.rechercher(chambre);
				if(chambres != null && !chambres.isEmpty()) hotel.setChambre(chambres);
				liste.add(hotel);
			}
		}
		
		return liste;
	}
	
	
	public ArrayList<Hotel> tousHotelAvecManager() throws SQLException, UtilisateurException, HotelException, ManagerException{
		ArrayList<Hotel> liste = new ArrayList<>();
		Hotel hotel = new Hotel();
		UtilisateurDao utilisateurdao = new UtilisateurDao();
	
		String sql = creationRequette(hotel,"selection");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"selection");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				hotel = remplireHotel(res);
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				liste.add(hotel);
			}
		}
		
		return liste;
	}
	
	
	
	
	public ArrayList<Hotel> rechercherEnDetail(Hotel hotel) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException{
		ArrayList<Hotel> liste = new ArrayList<>();
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		
		String sql = creationRequette(hotel,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				hotel = remplireHotel(res);				
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				chambre.setHotel(hotel);
				ArrayList<Chambre> chambres = chambredao.rechercher(chambre);
				if(chambres != null && !chambres.isEmpty()) hotel.setChambre(chambres);
				liste.add(hotel);
			}
		}
		
		return liste;
	}
	
	public ArrayList<Hotel> rechercher_en_detail_hotel_a_chambres_disponible(Hotel hotel) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException, PhotoException{
		ArrayList<Hotel> liste = new ArrayList<>();
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		
		String sql = creationRequette(hotel,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);

				hotel = remplireHotel(res);				
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) hotel.setPhotoPrincipale(photoPrincipale);
				
				chambre.setHotel(hotel);
				ArrayList<Chambre> chambres = chambredao.rechercher(chambre);
				if(chambres != null && !chambres.isEmpty()) {
					hotel.setChambre(chambres);
					liste.add(hotel);
				}
				
			}
		}
		
		return liste;
	}
	
	public Hotel trouver_en_detail_hotel_a_chambres_disponible(Hotel hotel) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException, PhotoException{
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		
		String sql = creationRequette(hotel,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);

				hotel = remplireHotel(res);				
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) hotel.setPhotoPrincipale(photoPrincipale);
				
				chambre.setHotel(hotel);
				ArrayList<Chambre> chambres = chambredao.rechercher(chambre);
				if(chambres != null && !chambres.isEmpty()) {
					hotel.setChambre(chambres);
					return hotel;
				}
				
			}
		}
		
		return null;
	}
	
	
	public ArrayList<Hotel> rechercherHotelDisponibleEnDetail(Hotel hotel,Reservation reservation) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException, PhotoException{
		ArrayList<Hotel> liste = new ArrayList<>();
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		ChambreDao chambredao = new ChambreDao();
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		
		Chambre chambre = new Chambre();
		
		String sql = creationRequette(hotel,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			
			while(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				hotel = remplireHotel(res);
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) hotel.setPhotoPrincipale(photoPrincipale);
				
				chambre.setHotel(hotel);
				chambre.setStatut("disponible");
				ArrayList<Chambre> chambres = chambredao.rechercher_chambre_disponible(chambre,reservation);
				
				if(chambres != null && !chambres.isEmpty()) {
					hotel.setChambre(chambres);
					liste.add(hotel);
				}
				
				
			}
		}
		
		return liste;
	}
	
	
	
	
	
	public ArrayList<Hotel> rechercherHotelDisponibleEnDetail(Reservation reservation) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException, PhotoException{
		ArrayList<Hotel> liste = new ArrayList<>();
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		ChambreDao chambredao = new ChambreDao();
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		Chambre chambre = new Chambre();
		Hotel hotel = new Hotel();
		hotel.setStatut("valide");
		String sql = creationRequette(hotel,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			
			while(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				hotel = remplireHotel(res);
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) hotel.setPhotoPrincipale(photoPrincipale);
				
				chambre.setHotel(hotel);
				chambre.setStatut("disponible");
				ArrayList<Chambre> chambres = chambredao.rechercherChambreDisponible(chambre,reservation);
				if(chambres != null && !chambres.isEmpty()) {
					hotel.setChambre(chambres);
					liste.add(hotel);
				}				
				
			}
		}
		
		return liste;
	}
	
	public Hotel trouverHotelDisponibleEnDetail(Hotel hotel,Reservation reservation) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException, PhotoException{
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		ChambreDao chambredao = new ChambreDao();
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		ArrayList<Photo> photos = new ArrayList<>();
		
		Chambre chambre = new Chambre();
		
		String sql = creationRequette(hotel,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			
			if(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				hotel = remplireHotel(res);				
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) {
					hotel.setPhotoPrincipale(photoPrincipale);
				}
				
				photos = photodao.photosDeHotel(hotel.getId());
				if(photos != null && !photos.isEmpty()) {
					hotel.setPhotos(photos);
				}
				
				chambre.setHotel(hotel);
				chambre.setStatut("disponible");
				ArrayList<Chambre> chambres = chambredao.rechercher_chambre_disponible(chambre,reservation);
				if(chambres != null && !chambres.isEmpty()) {
					hotel.setChambre(chambres);
					return hotel;
				}
				
				
			}
		}
		
		return null;
	}
	
	public ArrayList<Hotel> rechercherAvecManager(Hotel hotel) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException, PhotoException{
		ArrayList<Hotel> liste = new ArrayList<>();
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		
		String sql = creationRequette(hotel,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				
				hotel = remplireHotel(res);
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) hotel.setPhotoPrincipale(photoPrincipale);

				liste.add(hotel);
			}
		}
		
		return liste;
	}
	
	public double revenueMoi(Hotel hotel) {
		String sql = "SELECT h.nom , sum(r.prix_total) AS total FROM hotels h JOIN chambres c ON c.id_hotel = h.id JOIN reservations r ON c.id = r.id_chambre WHERE h.id = ? and r.statut in ('en_cours','terminee') group by h.id";
		return 0;
	}
	
	
	public ArrayList<Hotel> liste_hotel_n_premier_populaire(int n) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException, PhotoException{
		ArrayList<Hotel> liste = new ArrayList<>();
		String sql = "SELECT h.id AS id, count(c.id) FROM hotels h INNER JOIN chambres c ON c.id_hotel = h.id INNER JOIN reservations r ON r.id_chambre = c.id WHERE r.statut != 'annulee' GROUP BY  h.id ORDER BY count(c.id) DESC LIMIT ?";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, n);
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Hotel hotel = new Hotel();
				int id = res.getInt("id");
				hotel.setId(id);
				hotel.setStatut("valide");
				
				hotel = this.trouver_en_detail_hotel_disponible(hotel);
				if(hotel != null) {
					liste.add(hotel);
				}
			}
		}
		
		return liste;
	}
	
	
	public Hotel trouver_en_detail_hotel_disponible(Hotel hotel) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException, PhotoException{
		ArrayList<Hotel> liste = new ArrayList<>();
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		
		String sql = creationRequette(hotel,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				
				hotel = remplireHotel(res);
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) hotel.setPhotoPrincipale(photoPrincipale);

				return hotel;
			}
		}
		
		return null;
	}
	
	public ArrayList<Hotel> rechercherAvecChambre(Hotel hotel) throws SQLException, UtilisateurException, HotelException, ManagerException, ChambreException, PhotoException{
		ArrayList<Hotel> liste = new ArrayList<>();
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		
		String sql = creationRequette(hotel,"selection");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				hotel = remplireHotel(res);
				chambre.setHotel(hotel);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) hotel.setPhotoPrincipale(photoPrincipale);
				
				ArrayList<Chambre> chambres = chambredao.rechercher(chambre);
				if(chambres != null && !chambres.isEmpty()) hotel.setChambre(chambres);
				liste.add(hotel);
			}
		}
		
		return liste;
	}
	
	
	
	
	public Hotel trouverEnDetail(Hotel hotel) throws UtilisateurException, SQLException, HotelException, ManagerException, ChambreException, PhotoException {
		String sql = creationRequette(hotel,"rechercher");
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		ChambreDao chambredao = new ChambreDao();
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		ArrayList<Photo> photos = new ArrayList<>();
		
		Chambre chambre = new Chambre();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				hotel = remplireHotel(res);
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) hotel.setPhotoPrincipale(photoPrincipale);
				
				photos = photodao.photosDeHotel(hotel.getId());
				if(photos != null && !photos.isEmpty()) {
					hotel.setPhotos(photos);
				}
				
				chambre.setHotel(hotel);
				ArrayList<Chambre> chambres = chambredao.rechercherAvecPhoto(chambre);
				if(chambres != null && !chambres.isEmpty()) hotel.setChambre(chambres);
				return hotel;
			}
		}
		return null;
	}
	
	public Hotel trouver(Hotel hotel) throws UtilisateurException, SQLException, HotelException, ManagerException, ChambreException {
		String sql = creationRequette(hotel,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				hotel = remplireHotel(res);
				return hotel;
			}
		}
		return null;
	}
	
	
	public Hotel trouverAvecManager(Hotel hotel) throws UtilisateurException, SQLException, HotelException, ManagerException, ChambreException {
		String sql = creationRequette(hotel,"rechercher");
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		Chambre chambre = new Chambre();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				int idManager = res.getInt("id_manager");
				Utilisateur utilisateur = new Utilisateur();
				utilisateur.setId(idManager);
				hotel = remplireHotel(res);
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				return hotel;
			}
		}
		return null;
	}
	
	
	public Hotel trouverAvecChambre(Hotel hotel) throws UtilisateurException, SQLException, HotelException, ManagerException, ChambreException {
		String sql = creationRequette(hotel,"rechercher");
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				hotel = remplireHotel(res);
				chambre.setHotel(hotel);
				ArrayList<Chambre> chambres = chambredao.rechercher(chambre);
				if(chambres != null && !chambres.isEmpty()) hotel.setChambre(chambres);
				return hotel;
			}
		}
		return null;
	}
	
	
	public Hotel trouverAvecChambreDisponible(Hotel hotel) throws UtilisateurException, SQLException, HotelException, ManagerException, ChambreException, PhotoException {
		String sql = creationRequette(hotel,"rechercher");
		ChambreDao chambredao = new ChambreDao();
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		ArrayList<Photo> photos = new ArrayList<>();
		
		Chambre chambre = new Chambre();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				hotel = remplireHotel(res);
				chambre.setHotel(hotel);
				chambre.setStatut("disponible");
				
				photoPrincipale = photodao.trouverPhotoPrincipaleHotel(hotel.getId());
				if(photoPrincipale != null) hotel.setPhotoPrincipale(photoPrincipale);
				
				photos = photodao.photosDeHotel(hotel.getId());
				if(photos != null && !photos.isEmpty()) hotel.setPhotos(photos);
				
				ArrayList<Chambre> chambres = chambredao.rechercherAvecPhotoPrincipale(chambre);
				if(chambres != null && !chambres.isEmpty()) {
					hotel.setChambre(chambres);
					return hotel;
				}
				
			}
		}
		return null;
	}
	
	
	
	
	
	
	public Hotel trouverParId(int Id) throws UtilisateurException, SQLException, HotelException, ManagerException {
		String sql = "SELECT * FROM hotels WHERE id = ?";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, Id);
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				Hotel hotel = remplireHotel(res);
				return hotel;
			}
		}
		return null;
	}
	
	public int nombre_de_tous_le_reservation_dans_hotel(Hotel hotel) throws UtilisateurException, SQLException, HotelException, ManagerException {
		String sql = "SELECT count(h.id) AS total FROM hotels h INNER JOIN chambres c ON c.id_hotel = h.id INNER JOIN reservations r ON r.id_chambre = c.id WHERE h.id = ?";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, hotel.getId());
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				return res.getInt("total");
			}
		}
		return 0;
	}
	
	public int nombre_de_reservation_par_statut_dans_hotel(Hotel hotel, String statut) throws UtilisateurException, SQLException, HotelException, ManagerException {
		String sql = "SELECT count(h.id) AS total FROM hotels h INNER JOIN chambres c ON c.id_hotel = h.id INNER JOIN reservations r ON r.id_chambre = c.id WHERE r.statut = ? AND h.id = ?";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setString(1, statut);
			ps.setInt(2, hotel.getId());
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				return res.getInt("total");
			}
		}
		return 0;
	}
	
	

	private Hotel remplireHotel(ResultSet res) throws HotelException, SQLException {
		return new Hotel(res.getInt("id"), res.getString("nom"), res.getString("ville"), res.getString("adresse"),  res.getString("description"), res.getString("statut"));
	}
	
	
	
	public void ajouter(Hotel hotel) throws SQLException {
		String sql = creationRequette(hotel,"ajouter");

		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
					preparationRequette(ps,hotel,"ajouter");
					ps.executeUpdate();
			}	
	}
	
	
	public void modifier(Hotel hotel) throws SQLException {
		String sql = creationRequette(hotel,"modifier");

		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
					preparationRequette(ps,hotel,"modifier");
					ps.executeUpdate();
			}	
	}
	


	
	
	
	public void preparationRequette(PreparedStatement ps, Hotel hotel, String action) throws SQLException {
		String assigne = "";
		if(action=="rechercher") assigne = "%";
		
		int index = 1;
		
		if(hotel.getId() > 0) {
			ps.setInt(index, hotel.getId());
			index ++ ;
		}
		
		if(hotel.getNom() != null && !hotel.getNom().isBlank()) {
			ps.setString(index, assigne + hotel.getNom()+ assigne);
			index ++ ;
		}
		
		if(hotel.getVille() != null && !hotel.getVille() .isBlank()) {
			ps.setString(index, assigne + hotel.getVille()  + assigne);
			index ++ ;
		}
		
		if(hotel.getAdresse() != null && !hotel.getAdresse() .isBlank()) {
			ps.setString(index, assigne + hotel.getAdresse()  + assigne);
			index ++ ;
		}
		
		if(hotel.getDescription() != null && !hotel.getDescription() .isBlank()) {
			ps.setString(index, assigne + hotel.getDescription()  + assigne);
			index ++ ;
		}
		
		if(hotel.getStatut() != null && !hotel.getStatut().isBlank()) {
			ps.setString(index,  hotel.getStatut()  );
			index ++ ;
		}
		
		if(hotel.getManager() != null) {
			ps.setInt(index,  hotel.getManager().getId());
			index ++ ;
		}
		
		if(action.equals("modifier")) ps.setInt(index, hotel.getId());
	}
	
	
	public String creationRequette(Hotel hotel, String action) {
		String sql = "";
		String separation =" ";
		String assigne = "";
		
		if(action.equals("selection")) {
			separation = " ,";
			assigne = "";
		}
		if(action.equals("ajouter")) {
			separation = " ,";
			assigne = "";
		}
		
		if(action.equals("rechercher")) {
			separation = " AND ";
			assigne = " LIKE ?";
		}
		
		if(action.equals("compter")) {
			separation = " AND ";
			assigne = " = ?";
		}
		
		if(action.equals("modifier") ) {
			separation = " ,";
			assigne = " = ? ";
		}
		
		int index = 0;
		
		if(hotel.getId() > 0 ) {
			sql = sql + ( index==0?" ":separation) + " id "+ assigne;
			index ++ ;
		}
		
		if(hotel.getNom() != null && !hotel.getNom().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " nom "+ assigne;
			index ++ ;
		}
		
		if( hotel.getVille() != null && !hotel.getVille().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " ville "+ assigne;
			index ++ ;
		}
		
		if(hotel.getAdresse() != null && !hotel.getAdresse().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " adresse "+ assigne;
			index ++ ;
		}
		
		if(hotel.getDescription() != null && !hotel.getDescription().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " description "+ assigne;
			index ++ ;
		}
		
		if(hotel.getStatut() != null && !hotel.getStatut().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " statut "+ assigne;
			index ++ ;
		}
		
		if(hotel.getManager() != null ) {
			sql = sql + ( index==0?" ":separation)  + " id_manager "+ assigne;
			index ++ ;
		}
		

		
		if(action.equals("modifier")) {
			sql = "UPDATE hotels SET " + sql + " WHERE id = ?";
		}
		
		if(action.equals("selection")) {
			sql = "SELECT  * FROM hotels";
		}
		
		if(action.equals("rechercher")) {
			sql = "SELECT  * FROM hotels WHERE " + sql ;
		}
		
		if(action.equals("ajouter")) {
			String aremplir = "";
			for(int i = 1; i<= index ; i++) {
				aremplir += i==index?" ?":" ?,";
			}
			sql = "INSERT INTO hotels(" + sql + " ) VALUES ("+ aremplir + ")";
		}
		
		if(action.equals("compter")){
			sql = "SELECT COUNT(*) AS total FROM hotels WHERE " + sql;
		}
		
		System.out.println("requette  hotels "+ sql);
		return sql;
	}

}
