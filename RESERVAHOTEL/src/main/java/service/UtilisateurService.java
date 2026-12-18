package service;

import java.sql.SQLException;
import java.util.ArrayList;

import org.mindrot.jbcrypt.BCrypt;

import dao.UtilisateurDao;
import exception.UtilisateurException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Utilisateur;


public class UtilisateurService {
	private final UtilisateurDao  utilisateurdao = new UtilisateurDao();

	public ArrayList<Utilisateur> liste() throws SQLException, UtilisateurException {
		return utilisateurdao.tousUtilisateurs();
	}
	
	public ArrayList<Utilisateur> rechercher(Utilisateur utilisateur) throws SQLException, UtilisateurException {
		return utilisateurdao.rechercher(utilisateur);
	}
	
	public void inscrire(Utilisateur utilisateur, String confirme) throws UtilisateurException, SQLException {
		if(utilisateurdao.ExisteEmail(utilisateur.getEmail())) throw new UtilisateurException("Cet e-mail est déjà utilisé. ");
		if(!utilisateur.getMotDePasse().equals(confirme)) throw new UtilisateurException("Les mots de passe ne correspondent pas.");
		String hash = BCrypt.hashpw(utilisateur.getMotDePasse(), BCrypt.gensalt(12));
		utilisateur.setMotDePasse(hash);
		utilisateurdao.ajouter(utilisateur);
	}
	
	public void modifierMotDePasse(Utilisateur utilisateur,String nouveau, String confirme) throws UtilisateurException, SQLException {
		Utilisateur ancien = utilisateurdao.trouverParId(utilisateur.getId());
		if( ancien == null) throw new UtilisateurException("Aucun utilisateur cible. ");
		if(!BCrypt.checkpw(utilisateur.getMotDePasse(),ancien.getMotDePasse())) throw new UtilisateurException("Mot de passe incorecte.");
		if(!nouveau.equals(confirme)) throw new UtilisateurException("Les mots de passe ne correspondent pas.");
		String hash = BCrypt.hashpw(nouveau, BCrypt.gensalt(12));
		utilisateur.setMotDePasse(hash);
		utilisateurdao.modifier(utilisateur);
	}
	
	public void modifierProfil(Utilisateur utilisateur) throws UtilisateurException, SQLException {
		Utilisateur ancienne_utilisateur = utilisateurdao.trouverParId(utilisateur.getId()) ;
		if(ancienne_utilisateur == null) throw new UtilisateurException("Aucun utilisateur cible. ");
		if(utilisateurdao.ExisteEmail(utilisateur.getEmail()) && !ancienne_utilisateur.getEmail().equals(utilisateur.getEmail())) throw new UtilisateurException("Cet e-mail est déjà utilisé. ");
		utilisateurdao.modifier(utilisateur);
	}
	
	public void login(HttpServletRequest request, HttpServletResponse response,String email, String mot_de_passe) throws UtilisateurException, SQLException {
		Utilisateur utilisateur = utilisateurdao.trouverParEmail(email);
		
        if (utilisateur != null && mot_de_passe != null && BCrypt.checkpw(mot_de_passe, utilisateur.getMotDePasse())) {
            HttpSession session = request.getSession();
            request.changeSessionId();                      
            session.setAttribute("utilisateur", utilisateur);
            session.setMaxInactiveInterval(30 * 60);    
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
