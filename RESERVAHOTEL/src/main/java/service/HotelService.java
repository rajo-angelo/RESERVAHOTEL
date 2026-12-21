package service;

import java.sql.SQLException;
import java.util.ArrayList;

import dao.ChambreDao;
import dao.HotelDao;
import dao.UtilisateurDao;
import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.PhotoException;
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
	
	
//	SECURISER POUR LE SEULE MANAGER PEUX MOFIER
//	public void modifierHotel(Hotel hotel) throws SQLException , HotelException {
//		UtilisateurDao utilisateurdao = new UtilisateurDao();
//		try {
//			if(utilisateurdao.trouver(hotel.getManager())==null) {
//				throw new HotelException("Aucun manager compte de manager inscrit !");
//			}
//			hoteldao.modifier(hotel);
//		} catch (UtilisateurException e) {
//			throw new HotelException(e.getMessage());
//		} 
//	}
	
	
	public void modifierHotel(Hotel hotel) throws SQLException , HotelException {

		hoteldao.modifier(hotel);
	}
	
	
	public void ajouterUnChambre(Chambre chambre) throws ChambreException, SQLException {
		try {
			Hotel hotel = new Hotel();
			hotel.setId(chambre.getHotel().getId());
			hotel.setManager(chambre.getHotel().getManager());
			chambre.setHotel(hoteldao.trouver(hotel));
			chambredao.ajouter(chambre);
		} catch (UtilisateurException | HotelException | ManagerException e) {
			// TODO Auto-generated catch block
			throw new ChambreException(e.getMessage());
		} catch (SQLException e) {
			throw new SQLException(e);
		}
	}
	
	
	public Chambre trouverChambre(Chambre chambre) throws ChambreException, SQLException {
		try {
			return chambredao.trouver(chambre);
		} catch (UtilisateurException e) {
			// TODO Auto-generated catch block
			throw new ChambreException(e.getMessage());
		} catch (SQLException e) {
			throw new SQLException(e);
		}
	}
	
	public Chambre trouverChambreEnDetail(Chambre chambre) throws HotelException, SQLException {
		try {

			return chambredao.trouverDetail(chambre);

		} catch (ChambreException | UtilisateurException | ManagerException e) {
			// TODO Auto-generated catch block
			throw new HotelException(e.getMessage());
		} 
	}
	
	
	public Chambre trouver_chambre_avec_photo_complet(Chambre chambre) throws HotelException, SQLException, UtilisateurException, ChambreException, PhotoException, ManagerException {
		
			return chambredao.trouver_chambre_en_detail(chambre);
	}
	
	
	public void modifierChambre(Chambre chambre) throws ChambreException, SQLException {
		try {
			Chambre ancien = new Chambre();
			ancien.setId(chambre.getId());
			ancien.setHotel(chambre.getHotel());
			ancien = chambredao.trouver(ancien);
			if(ancien == null ) {
				throw new ChambreException("Chambre non trouvee !");
			}
			chambre.setId(ancien.getId());
			Hotel hotel = new Hotel();
			hotel.setId(chambre.getHotel().getId());
			hotel.setManager(chambre.getHotel().getManager());
			chambre.setHotel(hoteldao.trouver(hotel));
			chambredao.modifier(chambre);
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
		} catch (UtilisateurException  | ManagerException  | PhotoException | ChambreException e) {
			throw new HotelException(e.getMessage());
		} catch (SQLException e) {
			throw new SQLException(e);
		} 
	}
	
	public Hotel trouverValideAveChambreDisponible(Hotel hotel) throws HotelException , SQLException{
		
		try {
			hotel.setStatut("valide");
			return hoteldao.trouverAvecChambreDisponible(hotel);
		} catch (UtilisateurException  | ManagerException  | PhotoException | ChambreException e) {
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
	
	public ArrayList<Hotel> listeTousHotelsAvecManager() throws HotelException, SQLException, ManagerException   {
		try {
			return hoteldao.tousHotelAvecManager();
		} catch ( UtilisateurException e) {
			// TODO Auto-generated catch block
			throw new HotelException(e.getMessage());
		}
		
	}
	
	
	public ArrayList<Hotel> rechecherHotelDisponible(Hotel hotel, Reservation reservation) throws HotelException, SQLException   {
		try {
			hotel.setStatut("valide");
			return hoteldao.rechercherHotelDisponibleEnDetail(hotel, reservation);
			
		} catch ( HotelException | ManagerException | ChambreException | UtilisateurException | PhotoException e) {
			throw new HotelException(e.getMessage());
		}
		
	}
	
	public ArrayList<Hotel> rechecher_hotel_disponible(Hotel hotel, Reservation reservation) throws HotelException, SQLException   {
		try {
			hotel.setStatut("valide");
			return hoteldao.rechercherHotelDisponibleEnDetail(hotel, reservation);
			
		} catch ( HotelException | ManagerException | ChambreException | UtilisateurException | PhotoException e) {
			throw new HotelException(e.getMessage());
		}
		
	}
	
	public ArrayList<Hotel> rechecherHotelDisponible() throws HotelException, SQLException   {
		try {
			Hotel hotel = new Hotel();
			hotel.setStatut("valide");
			return hoteldao.rechercherAvecManager(hotel);
		} catch ( UtilisateurException  | HotelException | ManagerException | ChambreException | PhotoException e) {
			// TODO Auto-generated catch block
			throw new HotelException(e.getMessage());
		}	
	
	}
	
	public ArrayList<Hotel> rechecher_hotel_disponible_a_chaémbre_disponible() throws HotelException, SQLException   {
		try {
			Hotel hotel = new Hotel();
			hotel.setStatut("valide");
			return hoteldao.rechercher_en_detail_hotel_a_chambres_disponible(hotel);
		} catch ( UtilisateurException  | HotelException | ManagerException | ChambreException | PhotoException e) {
			// TODO Auto-generated catch block
			throw new HotelException(e.getMessage());
		}	
	
	}
	
	public ArrayList<Hotel> rechecherHotelDisponible(Hotel hotel) throws HotelException, SQLException   {
		try {
			hotel.setStatut("valide");
			return hoteldao.rechercherAvecManager(hotel);
		} catch ( UtilisateurException  | HotelException | ManagerException | ChambreException | PhotoException  e) {
			// TODO Auto-generated catch block
			throw new HotelException(e.getMessage());
		}	
	
	}

	
	public ArrayList<Hotel> rechecherHotelDisponible(Reservation reservation) throws HotelException, SQLException   {
		try {
			return hoteldao.rechercherHotelDisponibleEnDetail(reservation);
			
		} catch ( HotelException | ManagerException | PhotoException | ChambreException | UtilisateurException e) {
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
	
	public int nombreTotalHotel () throws SQLException {
		return hoteldao.nombreTotalHotel();
	}
	
	public int nombreHotelEnAttente() throws SQLException, HotelException {
		Hotel hotel = new Hotel();
		hotel.setStatut("en_attente");
		return hoteldao.compterHotel(hotel);
	}
	
	public int nombreHotelActive() throws SQLException, HotelException {
		Hotel hotel = new Hotel();
		hotel.setStatut("valide");
		return hoteldao.compterHotel(hotel);
	}
	
	
	public Hotel trouverChambreDisponibleDanshotel(Hotel hotel, Reservation reservation) throws SQLException, HotelException {
		try {
			hotel.setStatut("valide");
			return hoteldao.trouverHotelDisponibleEnDetail(hotel, reservation);
		} catch (  UtilisateurException  | PhotoException | ManagerException | ChambreException e) {
			// TODO Auto-generated catch block
			throw new HotelException(e.getMessage());
		}
	}


	public ArrayList<Hotel> n_hotel_populaire(int i) throws HotelException, SQLException {
		try {
			return hoteldao.liste_hotel_n_premier_populaire(i);
		} catch ( UtilisateurException |  HotelException | ManagerException | ChambreException | PhotoException e) {
			// TODO Auto-generated catch block
			throw new HotelException(e.getMessage());
		}
	}
}
