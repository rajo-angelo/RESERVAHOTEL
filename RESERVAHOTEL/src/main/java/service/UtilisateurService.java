package service;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

import org.mindrot.jbcrypt.BCrypt;

import dao.UtilisateurDao;
import dao.InscriptionDao.Verification;
import exception.UtilisateurException;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Utilisateur;
import util.EmailSender;


public class UtilisateurService {
	
    // ---- Les règles, modifiables à un seul endroit ----
    private static final int VALIDITE_MINUTES = 10;       // durée de vie d'un code
    private static final int MAX_TENTATIVES = 5;          // essais autorisés par code
    private static final int DELAI_RENVOI_SECONDES = 60;  // attente minimale entre deux envois

    // SecureRandom = générateur imprévisible (Math.random() serait devinable)
    private static final SecureRandom RNG = new SecureRandom();
    
	private final UtilisateurDao  utilisateurdao = new UtilisateurDao();
	
	public  Utilisateur inscrire(Utilisateur utilisateur, String confirme) throws UtilisateurException, SQLException, MessagingException {
		if(utilisateurdao.ExisteEmail(utilisateur.getEmail())) {
			throw new UtilisateurException("Cet e-mail est déjà utilisé. ");
		}
		if(!utilisateur.getMotDePasse().equals(confirme)) {
			throw new UtilisateurException("Les mots de passe ne correspondent pas.");
		}
		
		String hash = BCrypt.hashpw(utilisateur.getMotDePasse(), BCrypt.gensalt(12));
		utilisateur.setMotDePasse(hash);
	    String code = genererCode();                                     // ex : "048213"
	    String hashMdp = BCrypt.hashpw(code, BCrypt.gensalt(12));
	    utilisateur.setCodeVerification(hashMdp);
		
		int id = utilisateurdao.creer(utilisateur);
		Utilisateur u = utilisateurdao.trouverParId(id);
	      
	   
    	try {
			envoyerCode(u.getEmail(),code);
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			utilisateurdao.supprimer(u);
			throw e;
		}
    	System.out.println("EXISTE");
    	
    	//a supprimer si on verifie vraiment par email
    	u.setCodeVerification(code);  	
		return u;
	}
	
	public  Utilisateur trouver_compte_envoyer_code(Utilisateur utilisateur) throws UtilisateurException, SQLException, MessagingException {
		Utilisateur  utilisateur_trouver = utilisateurdao.trouverParEmail(utilisateur.getEmail());
		if(utilisateur_trouver == null ) {
			throw new UtilisateurException("Compte non trouver. ");
		}

	     String code = genererCode();                                     
	      
    	try {
			envoyerCode(utilisateur_trouver.getEmail(),code);
			utilisateurdao.change_code_verification(utilisateur_trouver.getId(), hacher(code));
		} catch (MessagingException e) {
			throw e;
		}
    	
    	//a supprimer si on verifie vraiment par email
    	utilisateur_trouver.setCodeVerification(code);
		return utilisateur_trouver;
	}
	
	
	
	private String hacher(String code) {
		return BCrypt.hashpw(code, BCrypt.gensalt(10));
	}
	
    private String genererCode() {
        return String.format("%06d", RNG.nextInt(1_000_000));
    }
	
    private void envoyerCode(String email, String code) throws MessagingException {
        String texte = "Bonjour,\n\n"
                + "Votre code de vérification est : " + code + "\n\n"
                + "Il est valable " + VALIDITE_MINUTES + " minutes.\n"
                + "Si vous n'êtes pas à l'origine de cette inscription, ignorez ce message.\n";
        System.out.println(texte);
        //        EmailSender.envoyer(email, "Votre code de vérification", texte);
    }
    
    public void renvoyerCode(String email) throws SQLException, MessagingException, UtilisateurException {

        Utilisateur u = utilisateurdao.trouverParEmail(email);
                

        if (u.estVerifiee()) {
            throw new IllegalArgumentException("Ce compte est déjà vérifié.");
        }

//         Anti-spam : on refuse si le dernier envoi date de moins de 60 secondes
//        if (v.dernierEnvoi() != null) {
//            long ecouleSec = (System.currentTimeMillis() - u.get().getTime()) / 1000;
//            if (ecouleSec < DELAI_RENVOI_SECONDES) {
//                throw new IllegalArgumentException("Patientez encore "
//                        + (DELAI_RENVOI_SECONDES - ecouleSec) + " seconde(s) avant de demander un nouveau code.");
//            }
//        }

        String code = genererCode();
//        dao.enregistrerNouveauCode(email, hacher(code), dans(VALIDITE_MINUTES), maintenant());
        envoyerCode(email, code);
    }

	public ArrayList<Utilisateur> liste() throws SQLException, UtilisateurException {
		return utilisateurdao.tousUtilisateurs();
	}
	
	public ArrayList<Utilisateur> rechercher(Utilisateur utilisateur) throws SQLException, UtilisateurException {
		return utilisateurdao.rechercher(utilisateur);
	}
	

	
	public void modifierMotDePasse(Utilisateur utilisateur,String nouveau, String confirme) throws UtilisateurException, SQLException {
		Utilisateur ancien = utilisateurdao.trouverParId(utilisateur.getId());
		if( ancien == null) {
			throw new UtilisateurException("Aucun utilisateur cible. ");
		}
		
		if(!BCrypt.checkpw(utilisateur.getMotDePasse(),ancien.getMotDePasse())) {
			throw new UtilisateurException("Mot de passe incorecte.");
		}
		
		if(!nouveau.equals(confirme)) {
			throw new UtilisateurException("Les mots de passe ne correspondent pas.");
		}
		
		String hash = BCrypt.hashpw(nouveau, BCrypt.gensalt(12));
		utilisateur.setMotDePasse(hash);
		utilisateurdao.modifier(utilisateur);
	}
	
	public void modifierMotDePasseOublier(Utilisateur utilisateur,String code,String nouveau, String confirme) throws UtilisateurException, SQLException {
		Utilisateur ancien = utilisateurdao.trouver_par_mail_avec_code_verification(utilisateur);
		
		if( ancien == null) {
			throw new UtilisateurException("Aucun utilisateur cible. ");
		}
		
		if(!BCrypt.checkpw(code,ancien.getCodeVerification())) {
			throw new UtilisateurException("Code incorecte.");
		}
		
		if(!nouveau.equals(confirme)) {
			throw new UtilisateurException("Les mots de passe ne correspondent pas.");
		}
		
		System.out.println(nouveau);
		String hash = BCrypt.hashpw(nouveau, BCrypt.gensalt(12));
		
		utilisateur.setId(ancien.getId());
		utilisateur.setMotDePasse(hash);

		utilisateurdao.modifier(utilisateur);
	}
	
	public void modifierProfil(Utilisateur utilisateur) throws UtilisateurException, SQLException {
		Utilisateur ancienne_utilisateur = utilisateurdao.trouverParId(utilisateur.getId()) ;
		if(ancienne_utilisateur == null) throw new UtilisateurException("Aucun utilisateur cible. ");
		if(utilisateurdao.ExisteEmail(utilisateur.getEmail()) && !ancienne_utilisateur.getEmail().equals(utilisateur.getEmail())) throw new UtilisateurException("Cet e-mail est déjà utilisé. ");
		utilisateurdao.modifier(utilisateur);
	}
	
	public Utilisateur login(String email, String mot_de_passe) throws UtilisateurException, SQLException {
		Utilisateur u = new Utilisateur();
		Utilisateur utilisateur = utilisateurdao.trouverParEmail(email);
		
		u.setMotDePasse(mot_de_passe);
		
        if (utilisateur != null && mot_de_passe != null && BCrypt.checkpw(mot_de_passe, utilisateur.getMotDePasse())) {   
            return utilisateur;
        } else {
        	throw new UtilisateurException("Email ou mot de passe incorrect.");
        }
	}
	
	public void logout(HttpServletRequest request, HttpServletResponse response)  {
        HttpSession session = request.getSession(false);
    	
        if(session !=null){
            session.invalidate();
        }
	}
	
	public Utilisateur trouver(Utilisateur utilisateur) throws UtilisateurException, SQLException {
		return utilisateurdao.trouver(utilisateur);
	}
	
	public int nombreTotalUtilisateurs() throws SQLException {
		return utilisateurdao.nombreUtilisateurTotal();
	}
	
	
		
}
