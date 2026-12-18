package model;

import exception.UtilisateurException;

public class Utilisateur {
    protected int id;
    protected String role;
    protected String nom;
    protected String email;
    protected String mot_de_passe;
    protected String date_inscription;
    protected String verification ;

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
            throw new UtilisateurException("Mot de passe troi !");
        }
        
        this.mot_de_passe = mot_de_passe;
    }
    
    
}


