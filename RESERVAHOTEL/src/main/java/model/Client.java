package model;

import java.util.ArrayList;

import exception.ClientException;
import exception.UtilisateurException;

public class Client extends Utilisateur{
	
	private ArrayList<Reservation> reservations ;
	
	public Client() {
		
	}
	
	public Client(int id, String role, String nom, String email, String mot_de_passe, String date_inscription,  ArrayList<Reservation> reservations) throws ClientException, UtilisateurException {
		super(id,role,nom,email,mot_de_passe,  date_inscription);
		this.setCommandes(reservations);
	}
	
	public Client(int id, String role, String nom, String email, String mot_de_passe,  String date_inscription) throws ClientException, UtilisateurException {
		super(id,role,nom,email,mot_de_passe, date_inscription);
	}
	
	
	public void setCommandes(ArrayList<Reservation> reservations) throws ClientException{
		if(reservations == null || reservations.isEmpty()) {
			throw new ClientException("Liste de reservation de client obligatoire");
		}
		
		this.reservations = reservations;
	}
	
}
