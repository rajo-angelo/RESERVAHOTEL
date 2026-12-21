package model;

import java.time.LocalDateTime;
import java.sql.Timestamp;
import exception.UtilisateurException;


public class Utilisateur {
    protected int id;
    protected String role;
    protected String nom;
    protected String email;
    protected String mot_de_passe;
    protected String date_inscription;
    protected String verification ;
    protected String code_verification;
    protected Timestamp dernier_envoi;
    protected Timestamp date_expiration_code;
    protected int tentatives = 0;

    public Utilisateur() {
    }

    public Utilisateur(int id, String role, String nom, String email, String mot_de_passe, String date_inscription) throws UtilisateurException {
        this.setId(id);
        this.setRole(role);
        this.setNom(nom);
        this.setEmail(email);
        this.setMotDePasse(mot_de_passe);
        this.setDateInscription(date_inscription);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws UtilisateurException {
        if (id < 0) {
            throw new UtilisateurException("L'ID de l'utilisateur doit être un entier positif !");
        }
        this.id = id;
    }


    public String getRole() {
        return role;
    }

    public void setRole(String role) throws UtilisateurException {
        if (role == null || role.isBlank()) {
            throw new UtilisateurException("Le rôle de l'utilisateur est obligatoire !");
        }
        this.role = role;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) throws UtilisateurException {
        if (nom == null || nom.isBlank()) {
            throw new UtilisateurException("Le nom de l'utilisateur est obligatoire !");
        }
        this.nom = nom;
    }
    
    public void setDateInscription(String inscription) throws UtilisateurException {
        if (inscription == null || inscription.isBlank()) {
            throw new UtilisateurException("Le nom de l'utilisateur est obligatoire !");
        }
        this.date_inscription = inscription;
    }
    
    public String getDateInscription() {
        return date_inscription;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws UtilisateurException {
        if (email == null || email.isBlank()) {
            throw new UtilisateurException("L'adresse email est obligatoire !");
        }
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new UtilisateurException("Le format de l'adresse email est invalide !");
        }
        this.email = email;
    }

    public String getMotDePasse() {
        return mot_de_passe;
    }
    
    public void setVerification(String verifie) throws UtilisateurException {
    	if(verifie == null || verifie.isBlank()) {
    		throw new UtilisateurException("Le statut de verification d'utilisateur ne doit etre vide");
    	}
    	
    	this.verification = verifie;
    }
    
    public boolean estVerifiee() throws UtilisateurException {
    	if(verification == null || verification.isBlank()) {
    		throw new UtilisateurException("Le statut de verification d'utilisateur ne doit etre vide");
    	}
    	return verification.equals("verifiee");
    }

    public void setMotDePasse(String mot_de_passe) throws UtilisateurException {
        if (mot_de_passe == null || mot_de_passe.isBlank()) {
            throw new UtilisateurException("Le mot de passe est obligatoire !");
        }
        if (mot_de_passe.length() < 6) {
            throw new UtilisateurException("Le mot de passe doit contenir au moins 6 caractères !");
        }
        
        if (mot_de_passe.length() > 70) {
            throw new UtilisateurException("Mot de passe tros long !");
        }
        
        this.mot_de_passe = mot_de_passe;
    }
    
    public void setCodeVerification(String code) throws UtilisateurException {
        if (code == null || code.isBlank()) {
            throw new UtilisateurException("Le code de verification est obligatoire !");
        }
        
        if (code.length() > 70) {
            throw new UtilisateurException("Mot de passe tros long !");
        }
        
        this.code_verification = code;
    }
    
    
    
    public String getCodeVerification() {
    	return code_verification;
    }
    
    public void setDateCodeExpiration(Timestamp date_expiration_code) throws UtilisateurException {
        if (date_expiration_code == null) {
            throw new UtilisateurException("Le date d'expiration ne peux pas etre vide !");
        }
        
        this.date_expiration_code = date_expiration_code;
    }
    
    public void setDateDernierEnvoi(Timestamp dernier_envoi) throws UtilisateurException {
        if (dernier_envoi == null) {
            throw new UtilisateurException("Le date de dernier envoi ne doit etre vide !");
        }
        
        this.dernier_envoi = dernier_envoi;
    }
    
    public void setTentative(int tentatives) throws UtilisateurException {
        if (tentatives < 0 ) {
            throw new UtilisateurException("Le nombre de tentaives peut etre entier positif !");
        }
        
        this.tentatives = tentatives;
    }
    
    
    
    public Timestamp getDateCodeExpiration() {
    	return date_expiration_code;
    }
    
    public Timestamp getDateDernierEnvoiCode() {
    	return dernier_envoi;
    }
    
    public int getTentatives() {
    	return tentatives;
    }
    
}


