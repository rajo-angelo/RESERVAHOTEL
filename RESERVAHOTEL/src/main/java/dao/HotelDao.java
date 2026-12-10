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
import exception.UtilisateurException;
import model.Chambre;
import model.Hotel;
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
				hotel = new Hotel(res.getInt("id"),res.getString("nom"), res.getString("ville"),res.getString("adresse"),res.getString("description"),res.getString("cle"));
				liste.add(hotel);
			}
		}
		
		return liste;
	}
	
	
	public Hotel trouver(Hotel hotel) throws UtilisateurException, SQLException, HotelException, ManagerException, ChambreException {
		String sql = creationRequette(hotel,"rechercher");
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		ChambreDao chambredao = new ChambreDao();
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
				hotel = new Hotel(res.getInt("id"),res.getString("nom"),res.getString("ville"),res.getString("adresse"),  res.getString("description"),res.getString("cle"));
				hotel.setManager(utilisateurdao.trouverUtilisateurManager(utilisateur));
				chambre.setHotel(hotel);
				hotel.setChambre(chambredao.rechercher(chambre));
				return hotel;
			}
		}
		return null;
	}
	
	public Hotel trouverParId(int Id) throws UtilisateurException, SQLException, HotelException, ManagerException {
		String sql = "SELECT * FROM hotels WHERE id = ?";
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, Id);
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				Hotel hotel = new Hotel(res.getInt("id"),res.getString("nom"),res.getString("ville"),res.getString("adresse"),  res.getString("description"),res.getString("cle"));
				return hotel;
			}
		}
		return null;
	}
	
	
	
	
	
	
	
	
	
	
	public void ajouter(Hotel hotel) throws SQLException {
		String sqlHotel = creationRequette(hotel,"ajouter");
		String sqlManager = "UPDATE utilisateurs SET role = ? WHERE id = ? ";
		try(Connection conn = ConnexionBd.getConnection()){
			conn.setAutoCommit(false);
				
			try {
				try (PreparedStatement ps = conn.prepareStatement(sqlManager)){
					ps.setString(1, "manager");
					ps.setInt(2, hotel.getManager().getId());
					ps.executeUpdate();
				}
					
				try (PreparedStatement ps = conn.prepareStatement(sqlHotel)){
					preparationRequette(ps,hotel,"ajouter");
					ps.executeUpdate();
				}
				
				conn.commit();
					
			} catch (SQLException e) {
				conn.rollback();                             // on annule tout en cas d'erreur
		        throw e;
		    }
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
		
		if(hotel.getCle() != null && !hotel.getCle().isBlank()) {
			ps.setString(index, assigne + hotel.getCle()  + assigne);
			index ++ ;
		}
		
		if(hotel.getManager() != null) {
			ps.setString(index, assigne + hotel.getManager().getId() + assigne);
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
		
		if(action.equals("modifier")) {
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
		
		if(hotel.getVille() != null && !hotel.getVille().isBlank()) {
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
		
		if(hotel.getCle() != null && !hotel.getCle().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " cle "+ assigne;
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
		
		System.out.println("requette  hotels "+ sql);
		return sql;
	}


}
