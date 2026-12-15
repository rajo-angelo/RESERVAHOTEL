package model;

import exception.ManagerException;
import exception.UtilisateurException;

public class Manager extends Utilisateur{
	private Hotel hotel;

	public Manager() {
		
	}
	
	public Manager(int id, String role, String nom, String email, String mot_de_passe, String date_inscription,Hotel hotel) throws UtilisateurException, ManagerException {
		super(id,role,nom,email,mot_de_passe,date_inscription);
		this.setHotel(hotel);
	}
	
	public Manager(int id, String role, String nom, String email, String mot_de_passe,  String date_inscription) throws UtilisateurException, ManagerException {
		super(id,role,nom,email,mot_de_passe,  date_inscription);
	}
	
	public void setHotel(Hotel hotel) throws ManagerException {
		if(hotel == null ) {
			throw new ManagerException("Aucun hotel trouvé pour le menager ! ");
		}
		
		this.hotel = hotel;
	}
	
	public Hotel getHotel() {
		return hotel;
	}
}
