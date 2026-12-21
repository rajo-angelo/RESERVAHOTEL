package service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;


import dao.ChambreDao;
import dao.ReservationDao;
import exception.ChambreException;
import exception.ClientException;
import exception.HotelException;
import exception.ManagerException;
import exception.PhotoException;
import exception.ReservationException;
import exception.UtilisateurException;
import jakarta.servlet.ServletException;
import model.Chambre;
import model.Client;
import model.Hotel;
import model.Reservation;

public class ReservationService {
	private final ChambreDao chambredao = new ChambreDao();
	private final ReservationDao reservationdao = new ReservationDao();
	
	public void creer(Reservation reservation) throws SQLException, ReservationException, HotelException, ManagerException, UtilisateurException, ChambreException, PhotoException {

			Chambre chambre = chambredao.trouver(reservation.getChambre());
			if(chambre==null) {
				throw new ReservationException("Cette chambre est indisponible pour le moment ! Choisissez autre heur ou date");
			}
			
			if(chambre.getCapacite() < reservation.getPersonnes()) {
				throw new ReservationException("La capacitee maximum de cette chambre est " + chambre.getCapacite());
			}
			
			Chambre chambredispo = chambredao.trouverChambreDisponible(reservation);
			if(chambredispo==null) {
				throw new ReservationException("Cette chambre est indisponible pour le moment ! Choisissez autre heur ou date");
			}
			
			reservation.setChambre(chambre);
			reservationdao.creer(reservation);

	}
	
	public void modifier(Reservation reservation) throws SQLException {
		reservationdao.modifier(reservation);
	}
	
	public Reservation AvantReservation(Reservation reservation) throws SQLException, ReservationException, UtilisateurException, ChambreException, HotelException, ManagerException, PhotoException {

			
			Chambre	chambre = chambredao.trouverChambreDisponibleDetail(reservation);

			if(chambre==null) {
				throw new ReservationException("Chambre indisponible !");
			}
			reservation.setChambre(chambre);
			
			return reservation;

	}
	
	
	public ArrayList<Reservation> monReservation(Client client) throws ReservationException , SQLException{
		
		try {
			Reservation reservation = new Reservation(client);
			return reservationdao.rechercherAvecChambre(reservation);
		} catch (  UtilisateurException | ChambreException | HotelException
				| ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
	
	public ArrayList<Reservation> listeReservatonDansHotel(Hotel hotel) throws ReservationException , SQLException{
		ArrayList<Reservation> reservations = new ArrayList<>();
		ArrayList<Reservation> liste = new ArrayList<>();
		try {
			if(hotel.getChambres() == null || hotel.getChambres().isEmpty()) {
				return liste;
			}
			String idChambreStr = "";
			for (Chambre chambre : hotel.getChambres()) {
				idChambreStr = (idChambreStr==""?"":(idChambreStr + ", ")) + chambre.getId();
			}
			reservations = reservationdao.liste_reservation_dans_hotel(idChambreStr);
			liste.addAll(reservations);
			return liste;
		} catch (  UtilisateurException | ClientException | ChambreException | HotelException
				| ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
	public ArrayList<Reservation> listeReservatonDansHotel(Hotel hotel, Reservation reservation) throws ReservationException , SQLException{
		ArrayList<Reservation> reservations = new ArrayList<>();
		ArrayList<Reservation> liste = new ArrayList<>();
		System.out.println("STATUT DE RESERVATION : "+ reservation.getStatut() + " ET DATE DE RESERVATION " + reservation.getDateReservation());
		try {
			
			if(hotel.getChambres() == null || hotel.getChambres().isEmpty()) {
				return liste;
			}
			String idChambreStr = "";
			for (Chambre chambre : hotel.getChambres()) {
				idChambreStr = (idChambreStr==""?"":(idChambreStr + ", ")) + chambre.getId();
			}
			reservations = reservationdao.recherche_reservation_dans_hotel(reservation,idChambreStr);
			liste.addAll(reservations);
			return liste;
		} catch (  UtilisateurException | ClientException | ChambreException | HotelException
				| ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
	public ArrayList<Reservation> listeReservatonEnAttentDansHotel(Hotel hotel) throws ReservationException , SQLException{
		ArrayList<Reservation> reservations = new ArrayList<>();
		ArrayList<Reservation> liste = new ArrayList<>();
		
		try {
			if(hotel.getChambres() == null || hotel.getChambres().isEmpty()) {
				return liste;
			}
			
			for (Chambre chambre : hotel.getChambres()) {
				Reservation reservation = new Reservation(chambre);
				reservation.setStatut("en_attent");
				reservations = reservationdao.rechercherAvecChambreDeHotel(reservation);
				if(reservations == null || reservations.isEmpty()) continue;
				liste.addAll(reservations);
			}
			
			return liste;
		} catch (  UtilisateurException | ClientException | ChambreException | HotelException
				| ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
	
	public ArrayList<Reservation> ReservatonAujourdHuiDansHotel(Hotel hotel) throws ReservationException , SQLException{
		ArrayList<Reservation> reservations = new ArrayList<>();
		ArrayList<Reservation> liste = new ArrayList<>();
		try {
			if(hotel.getChambres() == null || hotel.getChambres().isEmpty()) {
				return liste;
			}
			
			for (Chambre chambre : hotel.getChambres()) {
				Reservation reservation = new Reservation(chambre);
				String date = LocalDateTime.now().toString();
				date = date.split("T")[0];
				reservations = reservationdao.rechercherParDateDansHotel(reservation,date);

				if(reservations == null || reservations.isEmpty()) continue;
				liste.addAll(reservations);
			}
			
			return liste;
		} catch (  UtilisateurException | ClientException | ChambreException | HotelException
				| ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
	public ArrayList<Reservation> listeReservationConfirmerDansHotel(Hotel hotel) throws ReservationException , SQLException{
		ArrayList<Reservation> reservations = new ArrayList<>();
		ArrayList<Reservation> liste = new ArrayList<>();
		try {
			
			if(hotel.getChambres() == null || hotel.getChambres().isEmpty()) {
				return liste;
			}
			
			for (Chambre chambre : hotel.getChambres()) {
				Reservation reservation = new Reservation(chambre);
				reservation.setStatut("confirme");
				reservations = reservationdao.rechercherAvecChambreDeHotel(reservation);
				if(reservations == null || reservations.isEmpty()) continue;
				liste.addAll(reservations);
			}	
			return liste;
		} catch (  UtilisateurException | ClientException | ChambreException | HotelException
				| ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
	public int nombreTotalReservations() throws SQLException {
		return reservationdao.nombreTotalReservations();
	}
	
}
