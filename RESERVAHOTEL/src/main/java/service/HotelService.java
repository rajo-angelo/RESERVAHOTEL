package service;

import java.sql.SQLException;

import dao.HotelDao;
import dao.UtilisateurDao;
import exception.HotelException;
import exception.UtilisateurException;
import model.Hotel;

public class HotelService {
	private final HotelDao hoteldao = new HotelDao();
	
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
}
