package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import config.ConnexionBd;
import exception.ChambreException;
import exception.ClientException;
import exception.HotelException;
import exception.ManagerException;
import exception.UtilisateurException;
import model.Client;
import model.Hotel;
import model.Manager;
import model.Utilisateur;

public class ManagerDao {
	
	private Manager remplireUtilisateur(ResultSet res) throws UtilisateurException, ManagerException, SQLException{
		return new Manager(res.getInt("id"),res.getString("role"), res.getString("nom"), res.getString("email"),res.getString("mot_de_passe"), res.getString("date_inscription"));

	}
	
	public ArrayList<Manager> tousManager() throws SQLException, ManagerException, UtilisateurException{
		ArrayList<Manager> liste = new ArrayList<>();
		Manager manager = new Manager();
		manager.setRole("manager");
		String sql = creationRequette(manager,"selection");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,manager,"selection");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				liste.add(remplireUtilisateur(res));
			}
		} 
		
		return liste;
	}
	
	
	public ArrayList<Manager> rechercher(Manager manager) throws SQLException, ManagerException, UtilisateurException{
		ArrayList<Manager> liste = new ArrayList<>();
		manager.setRole("manager");
		String sql = creationRequette(manager,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,manager,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				liste.add(remplireUtilisateur(res));
			}
		} 
		
		return liste;
	}
	
	
	public Manager trouver(Manager manager) throws UtilisateurException, SQLException, ManagerException, HotelException, ChambreException {
		manager.setRole("manager");
		HotelDao hoteldao = new HotelDao();
		String sql = creationRequette(manager,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,manager,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				manager = remplireUtilisateur(res);
				Hotel hotel = new Hotel();
				hotel.setManager(manager);
				hotel = hoteldao.trouver(hotel);
				manager.setHotel(hotel);
				return manager;
			}
		}
		return null;
	}
	
	
	public void ajouter(Manager manager) throws SQLException {
		String sql = creationRequette(manager,"ajouter");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			
			preparationRequette(ps,manager,"ajouter");
			ps.executeUpdate();
		}
	}
	
	
	
	
	public void preparationRequette(PreparedStatement ps, Utilisateur utilisateur, String action) throws SQLException {
		String assigne = "";
		if(action=="rechercher") assigne = "%";
		
		int index = 1;
		
		if(utilisateur.getId() > 0) {
			ps.setInt(index, utilisateur.getId());
			index ++ ;
		}
		
		if(utilisateur.getNom() != null && !utilisateur.getNom().isBlank()) {
			ps.setString(index, assigne + utilisateur.getNom()+ assigne);
			index ++ ;
		}
		
		if(utilisateur.getEmail() != null && !utilisateur.getEmail().isBlank()) {
			ps.setString(index, assigne + utilisateur.getEmail() + assigne);
			index ++ ;
		}
		
		if(utilisateur.getMotDePasse() != null && !utilisateur.getMotDePasse().isBlank()) {
			ps.setString(index, assigne + utilisateur.getMotDePasse() + assigne);
			index ++ ;
		}
		
		if(utilisateur.getRole() != null && !utilisateur.getRole().isBlank()) {
			ps.setString(index, assigne + utilisateur.getRole() + assigne);
			index ++ ;
		}
		
		if(action.equals("modifier")) ps.setInt(index, utilisateur.getId());
	}
	
	
	public String creationRequette(Utilisateur utilisateur, String action) {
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
		
		if(utilisateur.getId() > 0 ) {
			sql = sql + ( index==0?" ":separation) + " id"+ assigne;
			index ++ ;
		}
		
		if(utilisateur.getNom() != null && !utilisateur.getNom().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " nom "+ assigne;
			index ++ ;
		}
		
		if(utilisateur.getEmail() != null && !utilisateur.getEmail().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " email "+ assigne;
			index ++ ;
		}
		
		if(utilisateur.getMotDePasse() != null && !utilisateur.getMotDePasse().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " mot_de_passe "+ assigne;
			index ++ ;
		}
		
		if(utilisateur.getRole() != null && !utilisateur.getRole().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " role "+ assigne;
			index ++ ;
		}
		

		
		if(action.equals("modifier")) {
			sql = "UPDATE utilisateurs SET " + sql + " WHERE id = ?";
		}
		
		if(action.equals("selection")) {
			sql = "SELECT  * FROM utilisateurs WHERE role = 'manager'";
		}
		
		if(action.equals("rechercher")) {
			sql = "SELECT  * FROM utilisateurs WHERE " + sql ;
		}
		
		if(action.equals("ajouter")) {
			String aremplir = "";
			for(int i = 1; i<= index ; i++) {
				aremplir += i==index?" ?":" ?,";
			}
			sql = "INSERT INTO utilisateurs(" + sql + " ) VALUES ("+ aremplir + ")";
		}
		
		System.out.println("requette  Manager "+ sql);
		return sql;
	}
}
