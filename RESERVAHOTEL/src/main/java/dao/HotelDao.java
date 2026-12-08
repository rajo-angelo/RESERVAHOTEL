package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import config.ConnexionBd;
import exception.UtilisateurException;
import model.Hotel;
import model.Utilisateur;

public class HotelDao {
	
	public ArrayList<Hotel> tousHotel() throws SQLException, UtilisateurException{
		ArrayList<Hotel> liste = new ArrayList<>();
		Hotel hotel = new Hotel();
		String sql = creationRequette(hotel,"selection");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"selection");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				
			}
		}
		
		return liste;
	}
	
	
	public Utilisateur trouver(Hotel hotel) throws UtilisateurException, SQLException {
		String sql = creationRequette(hotel,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,hotel,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				return new Utilisateur(res.getInt("id"),res.getString("role"), res.getString("nom"), res.getString("email"),res.getString("mot_de_passe"));
			}
		}
		return null;
	}
	
	public Utilisateur trouverParEmail(String email) throws UtilisateurException, SQLException {
		String sql = "SELECT *  FROM utilisateurs WHERE email = ?";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setString(1, email);
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				return new Utilisateur(res.getInt("id"),res.getString("role"), res.getString("nom"), res.getString("email"),res.getString("mot_de_passe"));
			}
		}

		return null;
	}
	
	public boolean ExisteEmail(String email) throws SQLException {
		String sql = "SELECT COUNT(*) AS n FROM utilisateurs WHERE email = ?";
		int nombre = 0;
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setString(1, email);
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				nombre = res.getInt("n");
			}
		}

		return nombre!=0;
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
