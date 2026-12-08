package model;

import java.util.ArrayList;

import exception.ClientException;
import exception.HotelException;

public class Hotel {
	
	private int id;
	private String ville;
	private String description;
	private Manager manager;
	private String nom;
	private ArrayList<Chambre> chambres;
	private String cle;
	
	public Hotel() {
		
	}
	
	public Hotel(int id, Manager manager, String nom, String ville, String description, String cle, ArrayList<Chambre> chambres) throws HotelException {
		this.setId(id);
		this.setManager(manager);
		this.setNom(nom);
		this.setVille(ville);
		this.setDescription(description);
		this.setCle(cle);
		this.setChambre(chambres);
	}
	
	public void setId(int id) throws HotelException{
		if(id <= 0) {
			throw new HotelException("l'Id d'Hotel doit etre un entier positive");
		}
		this.id = id;
	}
	
	
	public void setNom(String nom) throws HotelException{
		if(nom == null || nom.isBlank()) {
			throw new HotelException("Nom du client vide non valide");
		}
		this.nom = nom;
	}
	
	public void setCle(String cle) throws HotelException{
		if(cle == null || cle.isBlank()) {
			throw new HotelException("Cle vide d'hotel non valide ");
		}
		this.cle = cle;
	}
	
	public void setVille(String ville) throws HotelException{
		if(ville == null || ville.isBlank()) throw new HotelException("La ville d'hotel ne doit pas etre vide !");
		this.ville = ville;
	}
	
	public void setDescription(String description) throws HotelException{
		if(description == null || description.isBlank()) {
			throw new HotelException("Description d'hotel vide non valide !");
		}
		this.description = description;
	}
	
	
	public void setManager(Manager manager) throws HotelException{
		if(manager == null) {
			throw new HotelException("Manager d'hotel non trouver !");
		}
		this.manager = manager;
	}
	
	public void setChambre(ArrayList<Chambre> chambres) throws HotelException{
		if(chambres == null || chambres.isEmpty()) throw new HotelException("liste de chambre vide d'hotel non valide !");
		this.chambres = chambres;
	}
	
	
	public int getId() {
		return id;
	}
	
	public String getNom() {
		return nom;
	}
	
	public String getVille() {
		return ville;
	}
	
	public String getDescription() {
		return description;
	}
	
	public Manager getManager() {
		return manager;
	}
	
	public ArrayList<Chambre> getChambres(){
		return chambres;
	}
	
	public String getCle() {
		return cle;
	}
}
