package model;

import java.util.ArrayList;

import exception.ClientException;
import exception.HotelException;

public class Hotel {
	
	private int id;
	private String ville;
	private String description;
	private Manager manager;
	private String adresse;
	private String nom;
	private ArrayList<Chambre> chambres;
	private String statut;
	private Photo photoPrincipale;
	private ArrayList<Photo> photos;
	
	public Hotel() {
		
	}
	
	public Hotel(int id, String nom, String ville, String adresse, String description, String statut) throws HotelException {
		this.setId(id);
		this.setNom(nom);
		this.setVille(ville);
		this.setDescription(description);
		this.setAdresse(adresse);
		this.setStatut(statut);
	}
	
	public void setId(int id) throws HotelException{
		if(id <= 0) {
			throw new HotelException("l'Id d'Hotel doit etre un entier positive");
		}
		this.id = id;
	}
	
	
	public void setNom(String nom) throws HotelException{
		if(nom == null || nom.isBlank()) {
			throw new HotelException("Nom de l'hotel ne peut pas être vide");
		}
		this.nom = nom;
	}
	
	public void setStatut(String statut) throws HotelException{
		if(statut == null || statut.isBlank()) {
			throw new HotelException("La statut de l'hotel ne peut pas être vide");
		}
		this.statut = statut;
	}
	
	public void setVille(String ville) throws HotelException{
		if(ville == null || ville.isBlank()) throw new HotelException("La ville d'hotel ne doit pas etre vide !");
		this.ville = ville;
	}
	
	public void setDescription(String description) throws HotelException{
		if(description == null || description.isBlank()) {
			throw new HotelException("Description de l'hotel ne peut pas être vide!");
		}
		this.description = description;
	}
	
	public void setAdresse(String adresse) throws HotelException{
		if(adresse == null || adresse.isBlank()) {
			throw new HotelException("Description de l'hotel ne peut pas être vide!");
		}
		this.adresse = adresse;
	}
	
	
	public void setManager(Manager manager) throws HotelException{
		if(manager == null) {
			throw new HotelException("Aucun manager de l'Hotel  trouver !");
		}
		this.manager = manager;
	}
	
	public void setChambre(ArrayList<Chambre> chambres) throws HotelException{
		if(chambres == null || chambres.isEmpty()) throw new HotelException("liste de chambre  de l'hotel ne peut pas être vide !");
		this.chambres = chambres;
	}
	
	public void setPhotoPrincipale(Photo photoPrincipale ) throws HotelException{
		if(photoPrincipale == null) throw new HotelException("le photo principale  de l'hotel ne peut pas être vide !");
		this.photoPrincipale = photoPrincipale;
	}
	
	public ArrayList<Photo> getPhotos() {
		return photos;
	}
	
	public void setPhotos(ArrayList<Photo> photos) throws HotelException{
		if(photos == null || photos.isEmpty() ) throw new HotelException("le(s) photo(s)  de l'hotel ne peut pas être vide !");
		this.photos = photos;
	}
	
	public Photo getPhotoPrincipale() {
		return photoPrincipale;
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
	
	public String getStatut() {
		return statut;
	}
	
	public String getAdresse() {
		return adresse;
	}
}
