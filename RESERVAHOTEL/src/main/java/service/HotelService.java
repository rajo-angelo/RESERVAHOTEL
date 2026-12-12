package service;

import java.sql.SQLException;
import java.util.ArrayList;

import dao.ChambreDao;
import dao.HotelDao;
import dao.UtilisateurDao;
import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.UtilisateurException;
import model.Chambre;
import model.Hotel;
import model.Reservation;

public class HotelService {
	private final HotelDao hoteldao = new HotelDao();
	private final ChambreDao chambredao = new ChambreDao();
	
	public void creerHotel(Hotel hotel) throws SQLException , HotelException {
		UtilisateurDao utilisateurdao = new UtilisateurDao();
		try {
			if(utilisateurdao.trouver(hotel.getManager())==null) {
				throw new HotelException("Aucun manager compte de manager inscrit !");
			}
			hoteldao.ajouter(hotel);
		} catch (UtilisateurException e) {
			throw new HotelException(e.getMessage());
		} 
	}
	
	
	public void ajouterUnChambre(Chambre chambre) throws ChambreException, SQLException {
		try {
			chambre.setHotel(hoteldao.trouver(chambre.getHotel()));
			System.out.println(chambre.getHotel().getNom());
			chambredao.ajouter(chambre);
		} catch (UtilisateurException | HotelException | ManagerException e) {
			// TODO Auto-generated catch block
			throw new ChambreException(e.getMessage());
		} catch (SQLException e) {
			throw new SQLException(e);
		}
	}
	
	 
	public Hotel trouver(Hotel hotel) throws HotelException , SQLException{
		
		try {
			return hoteldao.trouverEnDetail(hotel);
		} catch (UtilisateurException  | ManagerException  | ChambreException e) {
			throw new HotelException(e.getMessage());
		} catch (SQLException e) {
			throw new SQLException(e);
		}
	}
	
	public ArrayList<Hotel> listeHotels() throws HotelException, SQLException   {
		try {
			return hoteldao.tousHotel();
		} catch ( UtilisateurException e) {
			// TODO Auto-generated catch block
			throw new HotelException(e.getMessage());
		}
		
	}
	
	
	public ArrayList<Hotel> rechecherHotelDisponible(Hotel hotel, Reservation reservation) throws HotelException, SQLException   {
		try {
			System.out.println("	SERVICE   ");
			return hoteldao.rechercherHotelDisponibleEnDetail(hotel, reservation);
			
		} catch ( HotelException | ManagerException | ChambreException | UtilisateurException e) {
			throw new HotelException(e.getMessage());
		}
		
	}
	
	public ArrayList<Hotel> rechecherHotelDisponible(Reservation reservation) throws HotelException, SQLException   {
		try {
			return hoteldao.rechercherHotelDisponibleEnDetail(reservation);
			
		} catch ( HotelException | ManagerException | ChambreException | UtilisateurException e) {
			throw new HotelException(e.getMessage());
		}
		
	}
	
	public ArrayList<Hotel> rechecher(Hotel hotel) throws HotelException, SQLException   {
		try {
			return hoteldao.rechercherEnDetail(hotel);
			
		} catch ( HotelException | ManagerException | ChambreException | UtilisateurException e) {
			throw new HotelException(e.getMessage());
		}
		
	}
	
	
	public Hotel rechercheChambreDisponibleDanshotel(Hotel hotel, Reservation reservation) throws SQLException, HotelException {
		try {
			return hoteldao.trouverHotelDisponibleEnDetail(hotel, reservation);
		} catch (  UtilisateurException  | ManagerException | ChambreException e) {
			// TODO Auto-generated catch block
			throw new HotelException(e.getMessage());
		}
	}
}
