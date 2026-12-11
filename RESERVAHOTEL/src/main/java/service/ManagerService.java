package service;

import java.sql.SQLException;

import dao.ManagerDao;
import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.UtilisateurException;
import model.Manager;

public class ManagerService {

	private final ManagerDao managerdao = new ManagerDao();
	
	public Manager trouver(Manager manager) throws ManagerException, SQLException {
		try {
			return managerdao.trouver(manager);
		} catch (UtilisateurException | HotelException | ChambreException e) {
			// TODO Auto-generated catch block
			throw new ManagerException(e.getMessage());
		}
	}
}
