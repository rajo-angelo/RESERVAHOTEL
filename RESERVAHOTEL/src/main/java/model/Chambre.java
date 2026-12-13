package model;

import exception.ChambreException;

public class Chambre {
	private int id;
	private Hotel hotel;
	private String nom;
	private String type;
	private double prix;
	private int capacite;
	private String description;
	private String statut;
	
	public Chambre() {
		
	}
	
	public Chambre(int id, String nom, String type, double prix, int capacite, String description, String statut) throws ChambreException {
		this.setId(id);
		this.setNom(nom);
		this.setType(type);
		this.setCapacite(capacite);
		this.setPrix(prix);
		this.setDescription(description);
		this.setStatut(statut);
	}
	
	public void setId(int id) throws ChambreException {
		if( id<=0 ) throw new ChambreException("l'ID doit etre un entier positive");
		this.id = id;
	}
	
	
	public void setHotel(Hotel hotel) throws ChambreException {
		if(hotel == null ) throw new ChambreException("Hotel n'existe pas !");
		this.hotel = hotel;
	}
	
	public void setNom(String nom) throws ChambreException {
		if(nom ==  null || nom.isBlank()) throw new ChambreException("Nom/Numero de chambre vide invalide !");
		this.nom = nom;
	}
	
	public void setPrix(double prix) throws ChambreException {
		if(prix<=0) throw new ChambreException("Le prix delocation par heure de chambre doit etre superieur ou egal a 0");
		this.prix = prix;
	}
	
	public void setCapacite(int capacite) throws ChambreException {
		if(capacite <= 0) throw new ChambreException("La capacite de chambre doit etre superieur a 0");
		this.capacite = capacite;
	}
	
	
	public void setDescription(String description) throws ChambreException {
		if(description == null || description.isBlank()) throw new ChambreException("La description de chambre vide non valide !");
		this.description = description;
	}
	
	public void setType(String type) throws ChambreException {
		if(type == null || type.isBlank()) throw new ChambreException("Le type de chambre vide non valide !");
		this.type = type;
	}
	
	public void setStatut(String statut) throws ChambreException {
		if(statut == null || statut.isBlank()) throw new ChambreException("Le type de chambre vide non valide !");
		this.statut = statut;
	}
	
	public int getId() {
		return id;
	}
	
	public Hotel getHotel() {
		return hotel;
	}
	
	public String getNom() {
		return nom;
	}
	
	public String getType()
	{
		return type;
	}
	
	public String getStatut()
	{
		return statut;
	}
	
	public double getPrix() {
		return prix;
	}
	
	public int getCapacite() {
		return capacite;
	}
	
	
	public String getDescription() {
		return description;
	}
}


