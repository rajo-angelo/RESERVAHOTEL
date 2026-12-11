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
import exception.ReservationException;
import exception.UtilisateurException;
import model.Chambre;
import model.Client;
import model.Reservation;

public class ReservationDao {

	public ArrayList<Reservation> tousReservation() throws SQLException, ReservationException{
		ArrayList<Reservation> liste = new ArrayList<>();
		
		Reservation reservation = new Reservation();
		
		String sql = creationRequette(reservation, "selection");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"selection");
			
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				reservation = new Reservation(res.getInt("id"), res.getString("date_reservation"), res.getString("date_depart"),res.getInt("durree"), res.getString("statut"));
				liste.add(reservation);
			}

		}
		
		return liste;
	}
	
	
	public ArrayList<Reservation> tousReservationAvecChambre() throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Reservation> liste = new ArrayList<>();
		
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		Reservation reservation = new Reservation();
		
		String sql = creationRequette(reservation, "selection");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"selection");
			ResultSet res = ps.executeQuery();
			
			while (res.next()) {
				chambre.setId(res.getInt("id_chambre"));
				reservation = new Reservation(res.getInt("id"), res.getString("date_reservation"), res.getString("date_depart"),res.getInt("durree"), res.getString("statut"));	
				reservation.setChambre(chambredao.trouverDetail(chambre));	
				liste.add(reservation);
			}

		}
		
		return liste;
	}
	
	
	
	public ArrayList<Reservation> rechercherAvecChambre() throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Reservation> liste = new ArrayList<>();
		
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		Reservation reservation = new Reservation();
		
		String sql = creationRequette(reservation, "selection");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"selection");
			ResultSet res = ps.executeQuery();
			
			while (res.next()) {
				chambre.setId(res.getInt("id_chambre"));
				reservation = new Reservation(res.getInt("id"), res.getString("date_reservation"), res.getString("date_depart"),res.getInt("durree"), res.getString("statut"));	
				reservation.setChambre(chambredao.trouverDetail(chambre));	
				liste.add(reservation);
			}

		}
		
		return liste;
	}
	
	
	public ArrayList<Reservation> rechercher(Reservation reservation) throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Reservation> liste = new ArrayList<>();
		
		String sql = creationRequette(reservation, "selection");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"selection");
			ResultSet res = ps.executeQuery();
			
			while (res.next()) {
				reservation = new Reservation(res.getInt("id"), res.getString("date_reservation"), res.getString("date_depart"),res.getInt("durree"), res.getString("statut"));		
				liste.add(reservation);
			}

		}
		
		return liste;
	}
	
	public ArrayList<Reservation> tousReservationAvecClient() throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Reservation> liste = new ArrayList<>();
		
		ClientDao clientdao = new ClientDao();
		Client client = new Client();
		Reservation reservation = new Reservation();
		
		String sql = creationRequette(reservation, "selection");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"selection");
			ResultSet res = ps.executeQuery();
			
			while (res.next()) {
				client.setId(res.getInt("id_utilisateur"));
				reservation = new Reservation(res.getInt("id"), res.getString("date_reservation"), res.getString("date_depart"),res.getInt("durree"), res.getString("statut"));	
				reservation.setClient(client);	
				liste.add(reservation);
			}

		}
		
		return liste;
	}
	
	
	public Reservation trouver(Reservation reservation) throws SQLException, ReservationException{
		
		
		String sql = creationRequette(reservation, "rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"rechercher");
			
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				reservation = new Reservation(res.getInt("id"), res.getString("date_reservation"), res.getString("date_depart"),res.getInt("durree"), res.getString("statut"));
				return reservation;
			}

		}
		
		return null;
	}
	
	public void creer(Reservation reservation) throws SQLException {
		
		String sql = creationRequette(reservation,"ajouter");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"ajouter");
			
			ps.executeUpdate();

			}

	}

	
	
	public void preparationRequette(PreparedStatement ps, Reservation reservation, String action) throws SQLException {
		String assigne = "";
		if(action=="rechercher") assigne = "%";
		
		int index = 1;
		
		if(reservation.getId() > 0) {
			ps.setInt(index, reservation.getId());
			index ++ ;
		}
		
		if(reservation.getClient() != null ) {
			if(action.equals("rechercher")) ps.setString(index, assigne +reservation.getClient().getId()  + assigne);
			else ps.setInt(index, reservation.getClient().getId());
			index ++ ;
		}
		
		if(reservation.getChambre() != null ) {
			if(action.equals("rechercher")) ps.setString(index, assigne +reservation.getChambre().getId()  + assigne);
			else ps.setInt(index, reservation.getChambre().getId());
			index ++ ;
		}
		
		
		if(reservation.getDateReservation() != null && !reservation.getDateReservation().isBlank()) {
			ps.setString(index, assigne + reservation.getDateReservation()+ assigne);
			index ++ ;
		}
		
		if(reservation.getDateDepart() != null && !reservation.getDateDepart() .isBlank()) {
			ps.setString(index, assigne + reservation.getDateDepart()  + assigne);
			index ++ ;
		}
		
		if(reservation.getDurree() > 0) {
			if(action.equals("rechercher")) ps.setString(index, assigne + reservation.getDurree()  + assigne);
			else ps.setInt(index, reservation.getDurree());
			index ++ ;
		}
		
		if(reservation.getPrixTotal() > 0) {
			if(action.equals("rechercher")) ps.setString(index, assigne + reservation.getPrixTotal()  + assigne);
			else ps.setDouble(index, reservation.getPrixTotal());
			index ++ ;
		}
		
		if(reservation.getStatus() != null && !reservation.getStatus().isBlank()) {
			ps.setString(index, assigne + reservation.getStatus()  + assigne);
			index ++ ;
		}
		
				
		if(action.equals("modifier")) ps.setInt(index, reservation.getId());
	}
	
	
	public String creationRequette(Reservation reservation, String action) {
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
		
		if(reservation.getId() > 0 ) {
			sql = sql + ( index==0?" ":separation) + " id "+ assigne;
			index ++ ;
		}
		
		if(reservation.getClient() != null) {
			sql = sql + ( index==0?" ":separation)  + " id_utilisateur "+ assigne;
			index ++ ;
		}
		
		if(reservation.getChambre() != null) {
			sql = sql + ( index==0?" ":separation)  + " id_chambre "+ assigne;
			index ++ ;
		}
		
		if(reservation.getDateReservation() != null && !reservation.getDateReservation().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " date_reservation "+ assigne;
			index ++ ;
		}
		
		if(reservation.getDateDepart() != null && !reservation.getDateDepart().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " date_depart "+ assigne;
			index ++ ;
		}
		
		
		
		if(reservation.getDurree() > 0 ) {
			sql = sql + ( index==0?" ":separation) + " durre "+ assigne;
			index ++ ;
		}
		
		
		if(reservation.getStatus() != null && !reservation.getStatus().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " description "+ assigne;
			index ++ ;
		}
		
		if(reservation.getPrixTotal() > 0 ) {
			sql = sql + ( index==0?" ":separation)  + " status "+ assigne;
			index ++ ;
		}
		
		
		if(action.equals("modifier")) {
			sql = "UPDATE reservations SET " + sql + " WHERE id = ?";
		}
		
		if(action.equals("selection")) {
			sql = "SELECT  * FROM reservations";
		}
		
		if(action.equals("rechercher")) {
			sql = "SELECT  * FROM reservations WHERE " + sql ;
		}
		
		if(action.equals("ajouter")) {
			String aremplir = "";
			for(int i = 1; i<= index ; i++) {
				aremplir += i==index?" ?":" ?,";
			}
			sql = "INSERT INTO reservations(" + sql + " ) VALUES ("+ aremplir + ")";
		}
		
		System.out.println("requette  chambre "+ sql);
		return sql;
	}


}
