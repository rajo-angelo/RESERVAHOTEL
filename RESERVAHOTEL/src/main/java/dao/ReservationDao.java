package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import config.ConnexionBd;
import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.ReservationException;
import exception.UtilisateurException;
import model.Chambre;
import model.Client;
import model.Hotel;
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
				reservation = remplirReservation(res);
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
				reservation = remplirReservation(res);				
				reservation.setChambre(chambredao.trouverDetail(chambre));	
				liste.add(reservation);
			}

		}
		
		return liste;
	}
	
	
	
	public ArrayList<Reservation> rechercherAvecChambre(Reservation reservation) throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Reservation> liste = new ArrayList<>();
		
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		
		String sql = creationRequette(reservation, "rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"rechercher");
			ResultSet res = ps.executeQuery();
			
			while (res.next()) {
				chambre.setId(res.getInt("id_chambre"));
				reservation = remplirReservation(res);				
				reservation.setChambre(chambredao.trouverDetail(chambre));	
				liste.add(reservation);
			}

		}
		
		return liste;
	}
	
	
	
	public ArrayList<Reservation> rechercherAvecChambreDeHotel(Reservation reservation) throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException{
		ArrayList<Reservation> liste = new ArrayList<>();
		
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		Hotel hotel = new Hotel();
		String sql = creationRequette(reservation,"rechercher");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"rechercher");
			ResultSet res = ps.executeQuery();
			chambre.setHotel(reservation.getChambre().getHotel());
			System.out.println("mandeha ny rechercher ");
			while (res.next()) {
				System.out.println("mandeha ny rechercher ");
//				chambre.setId(res.getInt("id_chambre"));
				reservation = remplirReservation(res);
//				chambre = chambredao.trouverDetail(chambre);
//				System.out.println(chambre);
//				if(chambre == null) continue;
//				reservation.setChambre(chambre);	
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
				reservation = remplirReservation(res);		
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
				reservation = remplirReservation(res);				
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
			if(res.next()) {
				reservation = remplirReservation(res);					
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
	
	
	private Reservation remplirReservation(ResultSet res) throws ReservationException, SQLException {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

		// 2. Récupérer la date depuis le ResultSet
		LocalDateTime dateReservation = res.getObject("date_reservation", LocalDateTime.class);

		// 3. Formater en String (en gérant le cas où la colonne est NULL en base)
		String date_reservation = (dateReservation != null) ? dateReservation.format(formatter) : "";
		
		LocalDateTime dateArrivee = res.getObject("date_arrive", LocalDateTime.class);

		// 3. Formater en String (en gérant le cas où la colonne est NULL en base)
		String date_arrive = (dateArrivee != null) ? dateArrivee.format(formatter) : "";
		
		LocalDateTime dateDepart = res.getObject("date_depart", LocalDateTime.class);

		// 3. Formater en String (en gérant le cas où la colonne est NULL en base)
		String date_depart = (dateDepart != null) ? dateDepart.format(formatter) : "";
		System.out.println(date_reservation + date_depart + date_arrive);
		return new Reservation(res.getInt("id"), date_reservation, date_depart,date_arrive, res.getString("statut"),res.getDouble("prix_total"));	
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
			System.out.println("Dans la preparation requette "+ reservation.getClient().getId());
			if(action.equals("rechercher")) ps.setString(index, assigne + reservation.getClient().getId()  + assigne);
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
		
		if(reservation.getDateExpiration() != null && !reservation.getDateExpiration() .isBlank()) {
			ps.setString(index, assigne + reservation.getDateExpiration()  + assigne);
			index ++ ;
		}
		
		if(reservation.getStatut() != null && !reservation.getStatut().isBlank()) {
			ps.setString(index, assigne + reservation.getStatut()  + assigne);
			index ++ ;
		}
		
		if(reservation.getPrixTotal() > 0) {
			if(action.equals("rechercher")) ps.setString(index, assigne + reservation.getPrixTotal()  + assigne);
			else ps.setDouble(index, reservation.getPrixTotal());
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
			System.out.println("Dans la creation requette "+ reservation.getClient().getId() + " Avant :" + sql );
			sql = sql + ( index==0?" ":separation) + " id_utilisateur "+ assigne;
			System.out.println("Dans la creation requette "+ reservation.getClient().getId() + " apres :" + sql );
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
		
		
		
		if(reservation.getDateExpiration() != null && !reservation.getDateExpiration().isBlank()) {
			sql = sql + ( index==0?" ":separation) + " date_arrive "+ assigne;
			index ++ ;
		}
		
		
		if(reservation.getStatut() != null && !reservation.getStatut().isBlank()) {
			sql = sql + ( index==0?" ":separation)  + " statut "+ assigne;
			index ++ ;
		}
		
		if(reservation.getPrixTotal() > 0 ) {
			sql = sql + ( index==0?" ":separation)  + " prix_total "+ assigne;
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
		
		System.out.println("requette  reservations :  "+ sql);
		return sql;
	}


}
