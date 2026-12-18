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
import exception.ClientException;
import exception.HotelException;
import exception.ManagerException;
import exception.ReservationException;
import exception.UtilisateurException;
import model.Chambre;
import model.Client;
import model.Reservation;
import model.Utilisateur;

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
	
	
	
	public ArrayList<Reservation> rechercherAvecChambreDeHotel(Reservation reservation) throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException, ClientException{
		ArrayList<Reservation> liste = new ArrayList<>();
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = reservation.getChambre();
		ClientDao clientdao = new ClientDao();
		String sql = creationRequette(reservation,"rechercher")+ " ORDER BY date_depart DESC";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"rechercher");
			ResultSet res = ps.executeQuery();
			while (res.next()) {
				reservation = remplirReservation(res);				
				Client client = new Client();
				client.setId(res.getInt("id_utilisateur"));
				client = clientdao.trouver(client);
				System.out.println(" Id utilisateur : "+ res.getInt("id_utilisateur") + " et Client est :" + client);
				reservation.setClient(client);
				Chambre c = chambredao.trouverDetail(chambre);
				reservation.setChambre(c);	
				liste.add(reservation);
			}

		}
		
		return liste;
	}
	
	public ArrayList<Reservation> recherche_reservation_dans_hotel(Reservation reservation, String idChambreStr) throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException, ClientException{
		ArrayList<Reservation> liste = new ArrayList<>();
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		ClientDao clientdao = new ClientDao();
		String sql = "SELECT * FROM reservations WHERE id_chambre in (?) AND statut = ?";
		System.out.println(" ID CHAMBRE : " + idChambreStr + " DANS RECHERCHE ET STATUT = "+ reservation.getStatut());
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			ps.setString(1, idChambreStr);
			ps.setString(2, reservation.getStatut());
			ResultSet res = ps.executeQuery();
			while (res.next()) {
				System.out.println(" ID CHAMBRE : " + idChambreStr + " PANDANT LE  RECHERCHE");
				reservation = remplirReservation(res);				
				Client client = new Client();
				client.setId(res.getInt("id_utilisateur"));
				client = clientdao.trouver(client);
				reservation.setClient(client);
				chambre.setId(res.getInt("id_chambre"));
				chambre = chambredao.trouverDetail(chambre);
				reservation.setChambre(chambre);	
				liste.add(reservation);
			}

		}
		
		return liste;
	}
	
	
	// les id des chambres sous forme chaine ex: 1,2,3,2
	public ArrayList<Reservation> liste_reservation_dans_hotel(String idChambreStr) throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException, ClientException{
		ArrayList<Reservation> liste = new ArrayList<>();
		ChambreDao chambredao = new ChambreDao();
		Chambre chambre = new Chambre();
		ClientDao clientdao = new ClientDao();
		String sql = "SELECT * FROM reservations WHERE id_chambre in (?) ";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			ps.setString(1, idChambreStr);
			ResultSet res = ps.executeQuery();
			while (res.next()) {
				Reservation reservation = remplirReservation(res);				
				Client client = new Client();
				client.setId(res.getInt("id_utilisateur"));
				client = clientdao.trouver(client);
				reservation.setClient(client);
				chambre.setId(res.getInt("id_chambre"));
				chambre = chambredao.trouverDetail(chambre);
				reservation.setChambre(chambre);	
				liste.add(reservation);
			}
		}	
		return liste;
	}
	
	
	public ArrayList<Reservation> rechercherParDateDansHotel(Reservation reservation, String date_depart) throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException, ClientException{
		ArrayList<Reservation> liste = new ArrayList<>();
		System.out.println("mandeha ny rechercher avec id_chambre "+ reservation.getChambre().getId() + " et statut " + reservation.getStatut() );
		ChambreDao chambredao = new ChambreDao();
		ClientDao clientdao = new ClientDao();
		Chambre chambre = reservation.getChambre();
		String sql = "SELECT * FROM reservations WHERE id_chambre = ? AND date_depart LIKE ? ORDER BY STR_TO_DATE(date_depart, '%d/%m/%Y %H:%i') DESC";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			ps.setInt(1, reservation.getChambre().getId());
			ps.setString(2, "%"+date_depart+"%");
			ResultSet res = ps.executeQuery();
			System.out.println("mandeha ny rechercher par date ajoudhui avec id_chambre "+ reservation.getChambre().getId() + " et statut " + reservation.getStatut() );
			while (res.next()) {
				reservation = remplirReservation(res);
				Client client = new Client();
				client.setId(res.getInt("id_utilisateur"));
				client = clientdao.trouver(client);
				reservation.setClient(client);
				Chambre c = chambredao.trouverDetail(chambre);
				reservation.setChambre(c);	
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
	
	public ArrayList<Reservation> tousReservationAvecClient() throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException, ClientException{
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
				client = clientdao.trouver(client);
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
	
	public int nombreTotalReservations() throws SQLException {
		String sql = "SELECT COUNT(*) AS total FROM reservations ";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			
			ResultSet res = ps.executeQuery();
			if(res.next()) {				
				return res.getInt("total");
			}
		}
		
		return 0;
	}
	
	public int compterReservations(Reservation reservation) throws SQLException {
		String sql = creationRequette(reservation,"compter");
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			
			preparationRequette(ps, reservation,"comter");
			ResultSet res = ps.executeQuery();
			if(res.next()) {				
				return res.getInt("total");
			}
		}
		
		return 0;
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
	
	public void modifier(Reservation reservation) throws SQLException {
		
		String sql = creationRequette(reservation,"modifier");
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			preparationRequette(ps, reservation,"modifier");
			
			ps.executeUpdate();

			}

	}
	
	
	
	
	
	
	public int terminerReservationsPassees() throws SQLException{
		String sql = "UPDATE reservations SET statut = 'terminee' WHERE statut IN ('confirmee','en_cours') AND date_arrive < CURDATE()";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){
			return ps.executeUpdate();
			}
	}
	
	public int expirerReservationSansReponse(int heurs) throws SQLException{
		String sql = "UPDATE reservations SET statut = 'expiree' WHERE statut = 'en_attente' AND (date_reservation < NOW() - INTERVAL ? HOUR OR date_depart < NOW())";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, heurs);
			return ps.executeUpdate();
			}
	}
	
	public int encoursReservation() throws SQLException{
		String sql = "UPDATE reservations SET statut = 'en_cours' WHERE statut = 'confirmee' AND NOW() BETWEEN date_depart AND date_arrive";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
				){

			return ps.executeUpdate();
			}
	}
	
	public int misAjoursAutomatiqueReservation(int heurs) throws SQLException {
		return terminerReservationsPassees() + expirerReservationSansReponse(heurs) + encoursReservation();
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
		return new Reservation(res.getInt("id"), date_reservation, date_depart,date_arrive, res.getString("statut"),res.getDouble("prix_total"), res.getInt("personnes"));	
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
		
		if(reservation.getPersonnes() > 0) {
			if(action.equals("rechercher")) ps.setString(index, assigne + reservation.getPersonnes()  + assigne);
			else ps.setDouble(index, reservation.getPersonnes());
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
		
		if(action.equals("compter")) {
			separation = " AND ";
			assigne = " = ?";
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
		
		
		if(reservation.getPersonnes() > 0 ) {
			sql = sql + ( index==0?" ":separation)  + " personnes "+ assigne;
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
		
		if(action.equals("compter")){
			sql = "SELECT COUNT(*) AS total FROM reservations WHERE " + sql;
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
