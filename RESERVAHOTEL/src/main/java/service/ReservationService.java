package service;

import java.sql.SQLException;
import java.util.ArrayList;


import dao.ChambreDao;
import dao.ReservationDao;
import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.ReservationException;
import exception.UtilisateurException;
import model.Chambre;
import model.Client;
import model.Hotel;
import model.Reservation;

public class ReservationService {
	private final ChambreDao chambredao = new ChambreDao();
	private final ReservationDao reservationdao = new ReservationDao();
	
	public void creer(Reservation reservation) throws SQLException, ReservationException {
		try {
			Chambre chambre = chambredao.trouverChambreDisponible(reservation);
			if(chambre==null) {
				throw new ReservationException("Chambre indisponible !");
			}
			reservation.setChambre(chambre);
			reservationdao.creer(reservation);
		} catch ( UtilisateurException | ChambreException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
	public Reservation AvantReservaion(Reservation reservation) throws SQLException, ReservationException {
		try {
			
			Chambre	chambre = chambredao.trouverChambreDisponibleDetail(reservation);

			if(chambre==null) {
				throw new ReservationException("Chambre indisponible !");
			}
			reservation.setChambre(chambre);
			
			return reservation;
		} catch ( UtilisateurException | ChambreException | HotelException | ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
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
		
		try {
			Chambre chambre = new Chambre();
			chambre.setHotel(hotel);
			Reservation reservation = new Reservation(chambre);
			return reservationdao.rechercherAvecChambreDeHotel(reservation);
		} catch (  UtilisateurException | ChambreException | HotelException
				| ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
	public ArrayList<Reservation> listeReservatonEnAttentDansHotel(Hotel hotel) throws ReservationException , SQLException{
		
		try {
			Chambre chambre = new Chambre();
			chambre.setHotel(hotel);
			Reservation reservation = new Reservation(chambre);
			reservation.setStatut("en_attent");
			return reservationdao.rechercherAvecChambreDeHotel(reservation);
		} catch (  UtilisateurException | ChambreException | HotelException
				| ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
	public ArrayList<Reservation> listeReservatonConfirmerDansHotel(Hotel hotel) throws ReservationException , SQLException{
		
		try {
			Chambre chambre = new Chambre();
			chambre.setHotel(hotel);
			Reservation reservation = new Reservation(chambre);
			reservation.setStatut("confirme");
			return reservationdao.rechercherAvecChambreDeHotel(reservation);
		} catch (  UtilisateurException | ChambreException | HotelException
				| ManagerException e) {
			// TODO Auto-generated catch block
			throw new ReservationException(e.getMessage());
		}
	}
	
}
