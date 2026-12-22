package service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.ChambreDao;
import dao.HotelDao;
import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.PhotoException;
import exception.UtilisateurException;
import model.Chambre;
import model.Hotel;
import model.Reservation;
import util.Config;

public class ChambreService {
	private final ChambreDao chambredao = new ChambreDao();
	private final HotelDao hoteldao = new HotelDao();
	

	
	public void ajouter(Chambre chambre) throws ChambreException, SQLException {
		try {
			chambre.setHotel(hoteldao.trouver(chambre.getHotel()));
			System.out.println(chambre.getHotel().getNom());
			chambredao.ajouter(chambre);
		} catch (UtilisateurException | HotelException | ManagerException e) {
			// TODO Auto-generated catch block
			throw new ChambreException(e.getMessage());
		}
	}
	
	
	public ArrayList<Chambre> tous_les_chambre_en_detail_dans_hotel(Hotel hotel) throws SQLException , ChambreException {
		 try {
			return chambredao.listeChambresEnDetailParIdHotel(hotel.getId());
		 } catch (UtilisateurException | ManagerException | HotelException e) {
			// TODO Auto-generated catch block
			throw new  ChambreException(e.getMessage());
		 }
	}
	
	public Chambre chambre_en_detail_dans_hotel(Chambre chambre) throws SQLException , ChambreException, PhotoException, UtilisateurException, HotelException, ManagerException {
		 
			return chambredao.trouver_chambre_en_detail(chambre);

	}
	
	public boolean estDisponible(Chambre chambre, Reservation reservation) throws SQLException, ChambreException {
		return chambredao.estDisponible(chambre, reservation);
	}

}

