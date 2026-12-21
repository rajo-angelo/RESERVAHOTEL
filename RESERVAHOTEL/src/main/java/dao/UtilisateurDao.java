package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Optional;

import config.ConnexionBd;
import dao.InscriptionDao.Verification;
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
	
	public Utilisateur trouverParEmailpourInscription(String email) throws UtilisateurException, SQLException {
		String sql = "SELECT *  FROM utilisateurs WHERE email = ? AND statut = 'non_verifiee'";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setString(1, email);
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				Utilisateur utilisateur = remplireUtilisateur(res);
//				utilisateur.setDateCodeExpiration(res.getLocalDateTime("code_expiration"));
				return utilisateur;
			}
		}

		return null;
	}
	
	public Utilisateur trouver_par_mail_avec_code_verification(Utilisateur utilisateur) throws UtilisateurException, SQLException {
		String sql = "SELECT *  FROM utilisateurs WHERE email = ?";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setString(1, utilisateur.getEmail());
			ResultSet res = ps.executeQuery();
			if(res.next()) {
				Utilisateur utilisateur_trouver = remplireUtilisateur(res);
				utilisateur_trouver.setCodeVerification(res.getString("code_verification"));
				System.out.println("CODE DE VERIFICATION TROUVER" + utilisateur_trouver.getCodeVerification() );
				return utilisateur_trouver;
			}
		}

		return null;
	}
	
	public Utilisateur lireVerification(Utilisateur utilisateur) throws SQLException, UtilisateurException {
		String sql = "SELECT id, email, statut, code_verification, code_expiration, tentatives, dernier_envoi "
		+ "FROM utilisateurs WHERE email = ?";
		try (Connection cn = ConnexionBd.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, utilisateur.getEmail());                          
			try (ResultSet rs = ps.executeQuery()) {
			if (rs.next()) {
				Utilisateur u = new Utilisateur();
				u.setEmail(rs.getString("email"));
				u.setId(rs.getInt("id"));
				u.setVerification( rs.getString("statut"));
				u.setCodeVerification(rs.getString("code_verification"));
				u.setDateCodeExpiration(rs.getTimestamp("code_expiration"));
				u.setTentative(rs.getInt("tentatives"));
				u.setDateDernierEnvoi(rs.getTimestamp("dernier_envoi"));
				
				return u;

			}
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
	
	
	public int creer(Utilisateur utilisateur) throws SQLException {
		String sql = "INSERT INTO utilisateurs(nom, email, mot_de_passe, role, date_inscription, statut , code_verification , code_expiration, dernier_envoi) VALUES (?, ?, ?, ?, NOW(), 'non_verifiee', ?, NOW() + INTERVAL 10 MINUTE , NOW())";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
				){		
			ps.setString(1, utilisateur.getNom());
			ps.setString(2, utilisateur.getEmail());
			ps.setString(3, utilisateur.getMotDePasse());
			ps.setString(4, utilisateur.getRole());
			ps.setString(5, utilisateur.getCodeVerification());
			ps.executeUpdate();
			
			try(ResultSet cles = ps.getGeneratedKeys()){
				cles.next();
				return cles.getInt(1);
			}
		}
	}
	
	public int EnregistrerNouveauCodeVerification(Utilisateur utilisateur) throws SQLException {
		String sql = "UPDATE utilisateurs SET code_verification = ?  , code_expiration = NOW() + INTERVAL 10 MINUTE, dernier_envoi = NOW() , tentatives = 0 WHERE email = ? AND statut = 'non_verifiee'";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
				){		
			ps.setString(1, utilisateur.getCodeVerification());
			ps.setString(2, utilisateur.getEmail());
			ps.executeUpdate();
			
			try(ResultSet cles = ps.getGeneratedKeys()){
				cles.next();
				return cles.getInt(1);
			}
		}
	}
	
	public void varifier(Utilisateur utilisateur) throws SQLException {
		
		String sql = "UPDATE utilisateurs SET statut = 'verifiee', code_verification = NULL , code_expiration = NULL , tentatives = 0 WHERE id = ?";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, utilisateur.getId());
			ps.executeUpdate();
		}
		
	}
	
	public void incrementerTantatives(Utilisateur utilisateur) throws SQLException {
		
		String sql = "UPDATE utilisateurs SET tantaives = ? WHERE email = ?";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, utilisateur.getTentatives());
			ps.setString(1, utilisateur.getEmail());
			ps.executeUpdate();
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
		Utilisateur utilisateur = new Utilisateur(res.getInt("id"),res.getString("role"), res.getString("nom"), res.getString("email"),res.getString("mot_de_passe"), res.getString("date_inscription"));
		utilisateur.setVerification(res.getString("statut"));
		return utilisateur;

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
			System.out.println("Normale : " +  utilisateur.getMotDePasse());
			ps.setString(index, utilisateur.getMotDePasse());
			System.out.println("Normale : " +  utilisateur.getMotDePasse());
			index ++ ;
		}
		
		if(utilisateur.getRole() != null && !utilisateur.getRole().isBlank()) {
			ps.setString(index, assigne + utilisateur.getRole() + assigne);
			index ++ ;
		}
		
		if(utilisateur.getCodeVerification() != null && !utilisateur.getCodeVerification().isBlank()) {
			ps.setString(index, utilisateur.getCodeVerification());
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
		
		if(utilisateur.getCodeVerification() != null && !utilisateur.getCodeVerification().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " code_verification "+ assigne;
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

	public void change_code_verification(int id, String code) throws SQLException {
		
		String sql = "UPDATE utilisateurs SET code_verification = ? WHERE id = ?";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			
			ps.setString(1, code);
			ps.setInt(2, id);
			ps.executeUpdate();
		}
	}


}
