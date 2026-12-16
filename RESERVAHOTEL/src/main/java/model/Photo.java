package model;

import exception.PhotoException;

public class Photo {
    private int id;
    private Integer idHotel;   
    private Integer idChambre;    
    private String chemin;     
    private boolean estPrincipale;

    public Photo() {}

    public Photo(Integer idHotel, Integer idChambre, String chemin, boolean estPrincipale) throws PhotoException {
       this.setIdHotel(idHotel);
        this.setIdChambre(idChambre);
        this.setChemin(chemin);
        this.setEstPrincipale(estPrincipale );
    }



    public int getId() { return id; }
    
    public void setId(int id) throws PhotoException
    { 
    	this.id = id; 
    }

    public Integer getIdHotel() { return idHotel; }
    public void setIdHotel(Integer hotelId) throws PhotoException {
//        if (idHotel == null && idChambre == null) {
//            throw new PhotoException("La photo doit appartenir à un hôtel ou à une chambre.");
//        }
        
        this.idHotel = hotelId; 
        
    }

    public Integer getIdChambre() { 
    	return idChambre; 
    	
    }
    
    
    public void setIdChambre(Integer idChambre) throws PhotoException { 
//        if (idHotel != null && idChambre != null) {
//            throw new PhotoException("La photo ne peut pas appartenir à la fois à un hôtel et à une chambre.");
//        }
    	this.idChambre = idChambre; 
    	
    }

    public String getChemin() { return chemin; }
    public void setChemin(String chemin) throws PhotoException { 
        if (chemin == null || chemin.isBlank()) {
            throw new PhotoException("Le nom du fichier est obligatoire.");
        }
    	this.chemin = chemin; 
    }

    public boolean isEstPrincipale() { 
    	return estPrincipale; 
    	
    }
    
    
    public void setEstPrincipale(boolean estPrincipale) {
    	this.estPrincipale = estPrincipale;
    	
    }
}