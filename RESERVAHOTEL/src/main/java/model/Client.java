package model;

import java.util.ArrayList;

import exception.ClientException;
import exception.UtilisateurException;

public class Client extends Utilisateur{
	
	private ArrayList<Reservation> reservations ;
	
	public Client() {
		
	}
	
	public Client(int id, String role, String nom, String email, String mot_de_passe,  ArrayList<Reservation> reservations) throws ClientException, UtilisateurException {
		super(id,role,nom,email,mot_de_passe);
		this.setCommandes(reservations);
	}
	
	public Client(int id, String role, String nom, String email, String mot_de_passe) throws ClientException, UtilisateurException {
		super(id,role,nom,email,mot_de_passe);
	}
	
	
	public void setCommandes(ArrayList<Reservation> reservations) throws ClientException{
		if(reservations == null || reservations.isEmpty()) {
			throw new ClientException("Liste de reservation de client obligatoire");
		}
		
		this.reservations = reservations;
	}
	
}
