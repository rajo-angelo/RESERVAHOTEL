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


public class ChambreDao {

	public ArrayList<Chambre> tousChambres() throws SQLException, UtilisateurException, ChambreException{
		ArrayList<Chambre> liste = new ArrayList<>();
		Chambre chambre = new Chambre();
		String sql = creationRequette(chambre,"selection");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"selection");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = remplirChambre(res);
				liste.add(chambre);
			}
		}		
		return liste;
	}
	
	public ArrayList<Chambre> tousChambreEnDetail() throws SQLException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Chambre> liste = new ArrayList<>();
		HotelDao hoteldao = new HotelDao();
		Chambre chambre = new Chambre();
		String sql = creationRequette(chambre,"rechercher");
		Hotel hotel = new Hotel();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = remplirChambre(res);
				hotel.setId(res.getInt("id_hotel"));
				hotel = hoteldao.trouverAvecManager(hotel);
				chambre.setHotel(hotel);
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	
	public ArrayList<Chambre> rechercher(Chambre chambre) throws SQLException, UtilisateurException, ChambreException{
		ArrayList<Chambre> liste = new ArrayList<>();
		String sql = creationRequette(chambre,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = remplirChambre(res);
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	
	
	public ArrayList<Chambre> rechercherAvecPhoto(Chambre chambre) throws SQLException, UtilisateurException, ChambreException, PhotoException{
		ArrayList<Chambre> liste = new ArrayList<>();
		String sql = creationRequette(chambre,"rechercher");
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		ArrayList<Photo> photos = new ArrayList<>();
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = remplirChambre(res);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
				if(photoPrincipale != null) {
					chambre.setPhotoPrincipale(photoPrincipale);
					System.out.println("MISY PHOTO PRINCIPALE CHAMBRE ATO");
				}
				
				photos = photodao.photosdeChambre(chambre.getId());
				if(photos != null && !photos.isEmpty()) {
					chambre.setPhotos(photos);
				}
				
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	

	
	
	
	public Chambre trouver(Chambre chambre) throws SQLException, UtilisateurException, ChambreException{
		
		String sql = creationRequette(chambre,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = remplirChambre(res);
				return chambre;
			}
		}
		
		return null;
	}
	
	public Chambre trouverParIdDetail(int idChambre) throws SQLException, UtilisateurException, ChambreException, HotelException, ManagerException{
		HotelDao hoteldao = new HotelDao();
		Chambre chambre = new Chambre();
		String sql = creationRequette(chambre,"rechercher");
		Hotel hotel = new Hotel();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				chambre = remplirChambre(res);
				hotel.setId(res.getInt("id_hotel"));
				hotel = hoteldao.trouverAvecManager(hotel);
				chambre.setHotel(hotel);
				return chambre;
			}
		}
		
		return null;
	}
	
	

	
	public ArrayList<Chambre> rechercherChambreDisponible(Reservation reservation) throws SQLException, UtilisateurException, ChambreException, PhotoException{
		
		ReservationDao reservationdao = new ReservationDao();
		reservationdao.misAjoursAutomatiqueReservation(48);
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
	
		
		ArrayList<Chambre> liste = new ArrayList<>();
		String sql = "SELECT * FROM chambres WHERE disponibilite = 'disponible' AND  id NOT IN (SELECT id_chambre FROM reservations WHERE statut IN ('confirmee', 'en_attente','en_cours') AND (date_depart BETWEEN ? AND ? OR date_arrive BETWEEN ? AND ? ))";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setString(1, reservation.getDateDepart());
			ps.setString(2, reservation.getDateExpiration());
			ps.setString(3, reservation.getDateDepart());
			ps.setString(4, reservation.getDateExpiration());
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Chambre chambre = remplirChambre(res);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
				if(photoPrincipale != null) {
					chambre.setPhotoPrincipale(photoPrincipale);
				}
				
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	
	public ArrayList<Chambre> rechercher_chambre_disponible(Reservation reservation) throws SQLException, UtilisateurException, ChambreException, PhotoException{
		
		ReservationDao reservationdao = new ReservationDao();
		reservationdao.misAjoursAutomatiqueReservation(48);
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
	
		
		ArrayList<Chambre> liste = new ArrayList<>();
		Chambre chambre = new Chambre();
		chambre.setStatut("disponible");
		String sql = requetteDisponibilite(chambre,reservation,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequetterDisponible(ps,chambre,reservation,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Chambre chambre_dispo = remplirChambre(res);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
				if(photoPrincipale != null) {
					chambre_dispo.setPhotoPrincipale(photoPrincipale);
				}
				
				liste.add(chambre_dispo);
			}
		}
		
		return liste;
	}
	
	
	public ArrayList<Chambre> rechercher_chambre_disponible(Chambre chambre, Reservation reservation) throws SQLException, UtilisateurException, ChambreException, PhotoException{
		
		ReservationDao reservationdao = new ReservationDao();
		reservationdao.misAjoursAutomatiqueReservation(48);
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
	
		
		ArrayList<Chambre> liste = new ArrayList<>();
		chambre.setStatut("disponible");
		String sql = requetteDisponibilite(chambre,reservation,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequetterDisponible(ps,chambre,reservation,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Chambre chambre_dispo = remplirChambre(res);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
				if(photoPrincipale != null) {
					chambre_dispo.setPhotoPrincipale(photoPrincipale);
				}
				
				liste.add(chambre_dispo);
			}
		}
		
		return liste;
	}
	
	public Chambre trouverChambreDisponible(Reservation reservation) throws SQLException, UtilisateurException, ChambreException, PhotoException, HotelException, ManagerException{
		
		ReservationDao reservationdao = new ReservationDao();
		reservationdao.misAjoursAutomatiqueReservation(48);
		
		HotelDao hoteldao = new HotelDao();
		Hotel hotel = new Hotel();
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		ArrayList<Photo> photos = new ArrayList<>();
		Chambre chambre = new Chambre();
		chambre.setStatut("disponible");
		
		String sql = requetteDisponibilite(chambre,reservation,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequetterDisponible(ps,chambre,reservation,"rechercher");

			ResultSet res = ps.executeQuery();
			if(res.next()) {
				chambre = remplirChambre(res);
				
			
					photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
					if(photoPrincipale != null) {
						chambre.setPhotoPrincipale(photoPrincipale);
					}
					
					photos = photodao.photosdeChambre(chambre.getId());
					if(photos != null && !photos.isEmpty()) {
						chambre.setPhotos(photos);
					}
							
					hotel.setId(res.getInt("id_hotel"));
					hotel = hoteldao.trouver(hotel);
					chambre.setHotel(hotel);
					return chambre;
				}
		}
		
		return null;
	}
	
	
	public boolean estDisponible(Chambre chambre, Reservation reservation) throws SQLException, ChambreException{
		
		ReservationDao reservationdao = new ReservationDao();
		reservationdao.misAjoursAutomatiqueReservation(48);
		chambre.setStatut("disponible");
		
		String sql = requetteDisponibilite(chambre,reservation,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequetterDisponible(ps,chambre,reservation,"rechercher");

			ResultSet res = ps.executeQuery();
			if(res.next()) {
					return true;
				}
		}	
		return false;
	}
	
	
	public Chambre trouverChambreDisponibleDetail(Reservation reservation) throws SQLException, UtilisateurException, ChambreException, HotelException, ManagerException, PhotoException{
		
		ReservationDao reservationdao = new ReservationDao();
		reservationdao.misAjoursAutomatiqueReservation(48);
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		ArrayList<Photo> photos = new ArrayList<>();
		Chambre chambre = new Chambre();
		
		String sql = requetteDisponibilite(chambre,reservation,"rechercher");
		HotelDao hoteldao = new HotelDao();
		Hotel hotel = new Hotel();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequetterDisponible(ps,chambre,reservation,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = remplirChambre(res);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
				if(photoPrincipale != null) {
					chambre.setPhotoPrincipale(photoPrincipale);
				}
				
				photos = photodao.photosdeChambre(chambre.getId());
				if(photos != null && !photos.isEmpty()) {
					chambre.setPhotos(photos);
				}
				
				
				hotel.setId(res.getInt("id_hotel"));
				hotel = hoteldao.trouver(hotel);
				chambre.setHotel(hotel);
				return chambre;
			}
		}
		return null;
	}
	
	
	private String requetteDisponibilite(Chambre chambre, Reservation reservation, String action) throws ChambreException {
		chambre.setStatut("disponible");
		String sql = creationRequette(chambre, action);

		
		if(reservation.getPersonnes() > 1 ) {
			sql = sql + " AND capacite > ? AND capacite < ? ";
		}
		
		if(reservation.getDateDepart() != null && !reservation.getDateDepart().isBlank() && reservation.getDateExpiration() != null && !reservation.getDateExpiration().isBlank() ) {
			sql = sql + " AND id NOT IN ( SELECT id_chambre FROM reservations WHERE statut IN ('confirmee', 'en_attente','en_cours')  AND (date_depart BETWEEN ? AND ? OR date_arrive BETWEEN ? AND ? ) )";
		}
				
		System.out.println("Requette rechercher chambre dispo : " + sql);
		return sql;
	}
	
	private int preparationRequetterDisponible(PreparedStatement ps, Chambre chambre, Reservation reservation, String action) throws SQLException {
		int index = 1;
		
		index = preparationRequette(ps,chambre, action);
		
		if(reservation.getPersonnes() > 1 ) {
			System.out.println("PERSONNES SUR LES RESERVATIONS : " + reservation.getPersonnes());
			ps.setInt(index, reservation.getPersonnes()-1);
			ps.setInt(index + 1 , reservation.getPersonnes()+1);
			index = index + 2 ;
		}
		
		if(reservation.getDateDepart() != null && !reservation.getDateDepart().isBlank() && reservation.getDateExpiration() != null && !reservation.getDateExpiration().isBlank() ) {
			ps.setString(index, reservation.getDateDepart());
			ps.setString(index + 1, reservation.getDateExpiration());
			ps.setString(index + 2, reservation.getDateDepart());
			ps.setString(index + 3, reservation.getDateExpiration());
			index = index + 4 ;
		}
		
		return index;
	}
	
	
	
	public ArrayList<Chambre> rechercherChambreDisponible(Chambre chambre, Reservation reservation) throws SQLException, UtilisateurException, ChambreException, PhotoException{
		ReservationDao reservationdao = new ReservationDao();
		reservationdao.misAjoursAutomatiqueReservation(48);
		
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		
		ArrayList<Chambre> liste = new ArrayList<>();
		String sql = "SELECT * FROM chambres WHERE disponibilite = 'disponible' AND id_hotel = ?  AND  id NOT IN (SELECT id_chambre FROM reservations WHERE statut IN ('confirmee', 'en_attente','en_cours') AND (date_depart BETWEEN ? AND ? OR date_arrive BETWEEN ? AND ? ) )";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){

			ps.setInt(1, chambre.getHotel().getId());
			ps.setString(2, reservation.getDateDepart());
			ps.setString(3, reservation.getDateExpiration());
			ps.setString(4, reservation.getDateDepart());
			ps.setString(5, reservation.getDateExpiration());
			
			
			ResultSet res = ps.executeQuery();
			
			while(res.next()) {
				chambre = remplirChambre(res);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
				System.out.println("AVANT DE RECHERCHE PHOTO PRINCIPALE DE CHAMBRE");
				if(photoPrincipale != null) {
					
					chambre.setPhotoPrincipale(photoPrincipale);
					System.out.println("Y A DES sdfsdf PHOTOS DE  CHAMBRE " + chambre.getPhotoPrincipale().getChemin());
				}
				
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	
	public ArrayList<Chambre> rechercherAvecPhotoPrincipale(Chambre chambre) throws SQLException, UtilisateurException, ChambreException, PhotoException, ChambreException{
		ArrayList<Chambre> liste = new ArrayList<>();
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		String sql = creationRequette(chambre,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = remplirChambre(res);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
				System.out.println("AVANT DE RECHERCHER DE PHOTO PRINCIPALE  DE  CHAMBRE");
				if(photoPrincipale != null) {
					chambre.setPhotoPrincipale(photoPrincipale);
					System.out.println("Y A DES  PHOTOS DE  CHAMBRE " + chambre.getPhotoPrincipale().getChemin());
				}
				
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	
	public Chambre trouver_chambre_en_detail(Chambre chambre) throws SQLException, UtilisateurException, ChambreException, PhotoException, ChambreException, HotelException, ManagerException{

		HotelDao hoteldao = new HotelDao();
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		ArrayList<Photo> photos = new ArrayList<>();
		Hotel hotel = new Hotel();
		String sql = creationRequette(chambre,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = remplirChambre(res);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
				if(photoPrincipale != null ) {
					chambre.setPhotoPrincipale(photoPrincipale);
				}
				
				photos = photodao.photosdeChambre(chambre.getId());
				if(photos != null && !photos.isEmpty()) {
					chambre.setPhotos(photos);
				}
				
				hotel.setId(res.getInt("id_hotel"));
				hotel = hoteldao.trouverAvecManager(hotel);
				chambre.setHotel(hotel);
				return chambre;
			}
		}
		
		return  null;
	}
	
	
	
	public ArrayList<Chambre> rechercherDetail(Chambre chambre) throws SQLException, UtilisateurException, ChambreException, HotelException, ManagerException, PhotoException{
		ArrayList<Chambre> liste = new ArrayList<>();
		HotelDao hoteldao = new HotelDao();
		
		
		PhotoDao photodao = new PhotoDao();
		Photo photoPrincipale = new Photo();
		
		
		String sql = creationRequette(chambre,"rechercher");
		Hotel hotel = new Hotel();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = remplirChambre(res);
				
				photoPrincipale = photodao.trouverPhotoPrincipaleChambre(chambre.getId());
				if(photoPrincipale != null) {
					chambre.setPhotoPrincipale(photoPrincipale);
				}
				
				hotel.setId(res.getInt("id_hotel"));
				hotel = hoteldao.trouverAvecManager(hotel);
				chambre.setHotel(hotel);
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	
	public ArrayList<Chambre> listeChambresEnDetailParIdHotel(int idHotel) throws SQLException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Chambre> liste = new ArrayList<>();
		HotelDao hoteldao = new HotelDao();
		String sql = "SELECT * FROM chambres WHERE id_hotel = ?";
		Hotel hotel = new Hotel();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, idHotel);
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Chambre chambre = remplirChambre(res);
				hotel.setId(res.getInt("id_hotel"));
				hotel = hoteldao.trouverAvecManager(hotel);
				chambre.setHotel(hotel);
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	
	public Chambre trouverDetail(Chambre chambre) throws SQLException, UtilisateurException, ChambreException, HotelException, ManagerException{
		HotelDao hoteldao = new HotelDao();
		String sql = creationRequette(chambre,"rechercher");
		Hotel hotel = new Hotel();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				chambre = remplirChambre(res);
				hotel.setId(res.getInt("id_hotel"));
				hotel = hoteldao.trouverAvecManager(hotel);
				chambre.setHotel(hotel);
				return chambre;
			}
		}
		
		return null;
	}
	
	public void ajouter(Chambre chambre) throws SQLException, UtilisateurException, ChambreException{
		String sql = creationRequette(chambre,"ajouter");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"ajouter");
			ps.executeUpdate();
		}
	}
	
	
	public void modifier(Chambre chambre) throws SQLException, UtilisateurException, ChambreException{
		String sql = creationRequette(chambre,"modifier");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"modifier");
			ps.executeUpdate();
		}
	}
	
	
	private Chambre remplirChambre(ResultSet res) throws ChambreException, SQLException {
		
		return new Chambre(res.getInt("id"),res.getString("nom"), res.getString("type"),res.getDouble("prix"), res.getInt("capacite"),res.getString("description"),res.getString("disponibilite"));
	}
	
	
	public int preparationRequette(PreparedStatement ps, Chambre chambre, String action) throws SQLException {
		String assigne = "";
		if(action=="rechercher") assigne = "%";
		
		int index = 1;
		
		if(chambre.getId() > 0) {
			ps.setInt(index, chambre.getId());
			index ++ ;
		}
		
		if(chambre.getNom() != null && !chambre.getNom().isBlank()) {
			ps.setString(index, assigne + chambre.getNom()+ assigne);
			index ++ ;
		}
		
		if(chambre.getType() != null && !chambre.getType() .isBlank()) {
			ps.setString(index, assigne + chambre.getType()  + assigne);
			index ++ ;
		}
		
		if(chambre.getPrix() > 0) {
			if(action.equals("rechercher")) ps.setString(index, assigne + chambre.getPrix()  + assigne);
			else ps.setDouble(index, chambre.getPrix());
			index ++ ;
		}
		
		if(chambre.getCapacite() > 0 ) {
			if(action.equals("rechercher")) ps.setString(index, assigne +chambre.getCapacite()  + assigne);
			else ps.setInt(index, chambre.getCapacite());
			index ++ ;
		}
		
		if(chambre.getDescription() != null && !chambre.getDescription() .isBlank()) {
			ps.setString(index, assigne + chambre.getDescription()  + assigne);
			index ++ ;
		}
		
		if(chambre.getStatut() != null && !chambre.getStatut() .isBlank()) {
			ps.setString(index, chambre.getStatut() );
			index ++ ;
		}
		
		if(chambre.getHotel() != null ) {
			if(action.equals("rechercher")) ps.setString(index, assigne +chambre.getHotel().getId()  + assigne);
			else ps.setInt(index, chambre.getHotel().getId());
			index ++ ;
		}
				
		if(action.equals("modifier")) ps.setInt(index, chambre.getId());
		
		return index;
	}
	
	
	public String creationRequette(Chambre chambre, String action) {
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
		
		if(action.equals("modifier")) {
			separation = " ,";
			assigne = " = ? ";
		}
		
		int index = 0;
		
		if(chambre.getId() > 0 ) {
			sql = sql + ( index==0?" ":separation) + " id "+ assigne;
			index ++ ;
		}
		
		if(chambre.getNom() != null && !chambre.getNom().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " nom "+ assigne;
			index ++ ;
		}
		
		if(chambre.getType() != null && !chambre.getType().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " type "+ assigne;
			index ++ ;
		}
		
		if(chambre.getPrix() > 0 ) {
			sql = sql + ( index==0?" ":separation) + " prix "+ assigne;
			index ++ ;
		}
		
		if(chambre.getCapacite() > 0 ) {
			sql = sql + ( index==0?" ":separation) + " capacite "+ assigne;
			index ++ ;
		}
		
		if(chambre.getDescription() != null && !chambre.getDescription().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " description "+ assigne;
			index ++ ;
		}
		
		if(chambre.getStatut() != null && !chambre.getStatut().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " disponibilite "+ assigne;
			index ++ ;
		}
		
		if(chambre.getHotel() != null ) {
			sql = sql + ( index==0?" ":separation)  + " id_hotel "+ assigne;
			index ++ ;
		}
		
		
		if(action.equals("modifier")) {
			sql = "UPDATE chambres SET " + sql + " WHERE id = ?";
		}
		
		if(action.equals("selection")) {
			sql = "SELECT  * FROM chambres";
		}
		
		if(action.equals("rechercher")) {
			sql = "SELECT  * FROM chambres WHERE " + sql ;
		}
		
		if(action.equals("ajouter")) {
			String aremplir = "";
			for(int i = 1; i<= index ; i++) {
				aremplir += i==index?" ?":" ?,";
			}
			sql = "INSERT INTO chambres(" + sql + " ) VALUES ("+ aremplir + ")";
		}
		
		System.out.println("requette  Chambre "+ sql);
		return sql;
	}



}
