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
			chambre.setHotel(hoteldao.trouver(chambre.gethotel()));
			System.out.println(chambre.gethotel().getNom());
			chambredao.ajouter(chambre);
		} catch (UtilisateurException | HotelException | ManagerException e) {
			// TODO Auto-generated catch block
			throw new ChambreException(e.getMessage());
		} catch (SQLException e) {
			throw new SQLException(e);
		}
	}
	
	 
	public Hotel trouver(Hotel hotel) throws  ManagerException , SQLException{
		
		try {
			return hoteldao.trouverEnDetail(hotel);
		} catch (UtilisateurException  | HotelException  | ChambreException e) {
			throw new ManagerException(e.getMessage());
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
}
