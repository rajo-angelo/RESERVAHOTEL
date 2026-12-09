package service;

import java.sql.SQLException;

import dao.ChambreDao;
import dao.HotelDao;
import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.UtilisateurException;
import model.Chambre;

public class ChambreService {
	private final ChambreDao chambredao = new ChambreDao();
	private final HotelDao hoteldao = new HotelDao();
	
	public void ajouter(Chambre chambre) throws ChambreException, SQLException {
		try {
			chambre.setHotel(hoteldao.trouver(chambre.gethotel()));
			System.out.println(chambre.gethotel().getNom());
			chambredao.ajouter(chambre);
		} catch (UtilisateurException | HotelException | ManagerException e) {
			// TODO Auto-generated catch block
			throw new ChambreException(e.getMessage());
		}
	}
}
