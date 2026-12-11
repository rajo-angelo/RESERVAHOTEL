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
				chambre = new Chambre(res.getInt("id"),res.getString("nom"), res.getString("type"),res.getDouble("prix"), res.getInt("capacite"),res.getString("description"));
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
				chambre = new Chambre(res.getInt("id"),res.getString("nom"), res.getString("type"),res.getDouble("prix"), res.getInt("capacite"),res.getString("description"));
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
				chambre = new Chambre(res.getInt("id"),res.getString("nom"), res.getString("type"),res.getDouble("prix"), res.getInt("capacite"),res.getString("description"));
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	
	
	
	public ArrayList<Chambre> rechercherDetail(Chambre chambre) throws SQLException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Chambre> liste = new ArrayList<>();
		HotelDao hoteldao = new HotelDao();
		String sql = creationRequette(chambre,"rechercher");
		Hotel hotel = new Hotel();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				chambre = new Chambre(res.getInt("id"),res.getString("nom"), res.getString("type"),res.getDouble("prix"), res.getInt("capacite"),res.getString("description"));
				hotel.setId(res.getInt("id_hotel"));
				hotel = hoteldao.trouverAvecManager(hotel);
				chambre.setHotel(hotel);
				liste.add(chambre);
			}
		}
		
		return liste;
	}
	
	public Chambre trouverDetail(Chambre chambre) throws SQLException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Chambre> liste = new ArrayList<>();
		HotelDao hoteldao = new HotelDao();
		String sql = creationRequette(chambre,"rechercher");
		Hotel hotel = new Hotel();
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,chambre,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				chambre = new Chambre(res.getInt("id"),res.getString("nom"), res.getString("type"),res.getDouble("prix"), res.getInt("capacite"),res.getString("description"));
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
	
	
	public void preparationRequette(PreparedStatement ps, Chambre chambre, String action) throws SQLException {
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
		
		if(chambre.gethotel() != null ) {
			if(action.equals("rechercher")) ps.setString(index, assigne +chambre.gethotel().getId()  + assigne);
			else ps.setInt(index, chambre.gethotel().getId());
			index ++ ;
		}
				
		if(action.equals("modifier")) ps.setInt(index, chambre.getId());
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
		
		if(chambre.gethotel() != null ) {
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
		
		System.out.println("requette  chambre "+ sql);
		return sql;
	}


}
