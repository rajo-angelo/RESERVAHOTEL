package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import config.ConnexionBd;
import exception.ClientException;
import exception.ManagerException;
import exception.UtilisateurException;
import model.Client;
import model.Manager;
import model.Reservation;
import model.Utilisateur;

public class UtilisateurDao {
	
	
	public ArrayList<Utilisateur> tousUtilisateurs() throws SQLException, UtilisateurException{
		ArrayList<Utilisateur> liste = new ArrayList<>();
		Utilisateur utilisateur = new Utilisateur();
		String sql = creationRequette(utilisateur,"selection");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,utilisateur,"selection");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				liste.add(remplireUtilisateur(res));
			}
		}
		
		return liste;
	}
	
	public ArrayList<Utilisateur> rechercher(Utilisateur utilisateur) throws SQLException, UtilisateurException{
		ArrayList<Utilisateur> liste = new ArrayList<>();
		String sql = creationRequette(utilisateur,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,utilisateur,"rechercher");
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				liste.add(remplireUtilisateur(res));
			}
		}
		
		return liste;
	}
	
	
	public Utilisateur trouver(Utilisateur utilisateur) throws UtilisateurException, SQLException {
		String sql = creationRequette(utilisateur,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,utilisateur,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				return remplireUtilisateur(res);
			}
		}
		return null;
	}
	

	
	
	public Utilisateur trouverParId(int id) throws UtilisateurException, SQLException {
		String sql = "SELECT * FROM utilisateurs WHERE id = ?";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, id);
			ResultSet res = ps.executeQuery();
			if(res.next()) {

				return remplireUtilisateur(res);
			}
		}
		return null;
	}
	
	public Manager trouverUtilisateurManager(Utilisateur utilisateur) throws UtilisateurException, SQLException, ManagerException {
		utilisateur.setRole("manager");
		String sql = creationRequette(utilisateur,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,utilisateur,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				return new Manager(res.getInt("id"),res.getString("role"), res.getString("nom"), res.getString("email"),res.getString("mot_de_passe"), res.getString("date_inscription"));
			}
		}
		return null;
	}
	
	
	public Client trouverUtilisateurClient(Utilisateur utilisateur) throws UtilisateurException, SQLException, ClientException {
		utilisateur.setRole("client");
		String sql = creationRequette(utilisateur,"rechercher");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			preparationRequette(ps,utilisateur,"rechercher");
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				return new Client(res.getInt("id"),res.getString("role"), res.getString("nom"), res.getString("email"),res.getString("mot_de_passe"), res.getString("date_inscription"));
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
				return remplireUtilisateur(res);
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
	
	
	
	
	public int ajouter(Utilisateur utilisateur) throws SQLException {
		String sql = creationRequette(utilisateur,"ajouter");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
				){		
			preparationRequette(ps,utilisateur,"ajouter");
			ps.executeUpdate();
			
			try(ResultSet cles = ps.getGeneratedKeys()){
				cles.next();
				return cles.getInt(1);
			}
		}
	}
	
	public void modifier(Utilisateur utilisateur) throws SQLException {
		String sql = creationRequette(utilisateur,"modifier");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			
			preparationRequette(ps,utilisateur,"modifier");
			ps.executeUpdate();
		}
	}
	
	
	public void supprimer(Utilisateur utilisateur) throws SQLException {
		String sql = "DELETE FROM utilisateurs WHERE id = ? ";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, utilisateur.getId());
			ps.executeUpdate();
		}
	}
	
	
	public int nombreUtilisateurTotal() throws SQLException {
		String sql = "SELECT COUNT(*) AS total FROM utilisateurs";
		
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
	
	
	public int compterUtilisateur(Utilisateur utilisateur) throws SQLException {
		String sql = creationRequette(utilisateur,"compter");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			
			preparationRequette(ps, utilisateur,"compter");
			ResultSet res = ps.executeQuery();
			if(res.next()) {				
				return res.getInt("total");
			}
		}
		
		return 0;
	}
	
	
	
	private Utilisateur remplireUtilisateur(ResultSet res) throws UtilisateurException, SQLException {
		return new Utilisateur(res.getInt("id"),res.getString("role"), res.getString("nom"), res.getString("email"),res.getString("mot_de_passe"), res.getString("date_inscription"));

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
		
		if(action.equals("compter")) {
			separation = " AND ";
			assigne = " = ?";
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
			sql = "SELECT  * FROM utilisateurs";
		}
		
		if(action.equals("rechercher")) {
			sql = "SELECT  * FROM utilisateurs WHERE " + sql ;
		}
		
		if(action.equals("compter")) {
			sql = "SELECT  COUNT(*) AS total FROM utilisateurs WHERE " + sql ;
		}
		
		if(action.equals("ajouter")) {
			String aremplir = "";
			for(int i = 1; i<= index ; i++) {
				aremplir += i==index?" ?":" ?,";
			}
			sql = "INSERT INTO utilisateurs(" + sql + " ) VALUES ("+ aremplir + ")";
		}
		
		System.out.println("requette  Utilisateurs "+ sql);
		return sql;
	}


}
