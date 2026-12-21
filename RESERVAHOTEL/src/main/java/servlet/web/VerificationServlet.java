package servlet.web;

import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Utilisateur;

import java.io.IOException;
import java.sql.SQLException;

import exception.UtilisateurException;
import service.InscriptionService;
import service.UtilisateurService;


@WebServlet("/verification")
public class VerificationServlet extends HttpServlet {

    private final InscriptionService service = new InscriptionService();
    private final UtilisateurService utilisateurservice = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = emailEnAttente(req);
        if (email == null) {                                   
            resp.sendRedirect(req.getContextPath() + "/inscription");
            return;
        }
        
        String action = req.getParameter("action");
        
        if(action != null && action.equals("changermotdepasse")) {
            int arobase = email.indexOf('@');
            String masque = (arobase > 1) ? email.charAt(0) + "***" + email.substring(arobase) : email;
            req.setAttribute("emailMasque", masque);
            
            //a supprimer si on verifie vraiement l'email
            req.setAttribute("info",  "Votre code de vérification est : " + code(req));
            
            
            req.getRequestDispatcher("WEB-INF/views/public/changerMotDePasse.jsp").forward(req, resp);
            
        } else {
        
        	afficher(req, resp, email);
        }
        
        
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String email = emailEnAttente(req);
        String action = req.getParameter("action");
        boolean trouver = action!=null&&action.equals("trouver");
        
        if (email == null && !trouver) {
            resp.sendRedirect(req.getContextPath() + "/inscription");
            return;
        }

       
        System.out.println("DANS VERIFICATION DONT L'ACTION EST :" +action);

        switch(action) {
        
        case "valider":
	        try {
	            if ("renvoyer".equals(action)) {
	                service.renvoyerCode(email);
	                req.setAttribute("info", "Un nouveau code vient d'être envoyé.");
	            } else {
	                service.verifier(email, req.getParameter("code"));
	
	                // Succès : on oublie l'email en attente et on envoie vers la connexion
	                req.getSession().removeAttribute("emailAVerifier");
	                resp.sendRedirect(req.getContextPath() + "/login");  // <-- adaptez à votre page de connexion
	                return;
	            }
	        } catch (IllegalArgumentException e) {
	            req.setAttribute("erreur", e.getMessage());
	        } catch (MessagingException e) {
	            getServletContext().log("Échec du renvoi de l'email", e);
	            req.setAttribute("erreur", "Impossible d'envoyer l'email. Réessayez plus tard.");
	        } catch (SQLException e) {
	            throw new ServletException(e);
	        }
	
	        afficher(req, resp, email);
	        break;
	        
       case "oublier":
        	Utilisateur utilisateur = new Utilisateur();
            try {
            	utilisateur.setEmail(email);
				utilisateurservice.modifierMotDePasseOublier(utilisateur, req.getParameter("code"),req.getParameter("nouveamotdepasse"),req.getParameter("confirme"));
	            req.getSession().removeAttribute("emailAVerifier");
	            resp.sendRedirect(req.getContextPath() + "/login"); 
	            
	            return;
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			} catch (UtilisateurException e) {
				// TODO Auto-generated catch block
				req.setAttribute("erreur", e.getMessage());
			} 
            
            req.getRequestDispatcher("WEB-INF/views/public/changerMotDePasse.jsp").forward(req, resp);

        	
        	break;
        	
       case "renvoyer":
       	
			try {
				
				service.renvoyerCode(email);
				req.setAttribute("info", "Un nouveau code vient d'être envoyé.");
			} catch (MessagingException e) {
				getServletContext().log("Échec du renvoi de l'email", e);
				req.setAttribute("erreur", "Impossible d'envoyer l'email. Réessayez plus tard.");
			}
			
			catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			}
			
           req.setAttribute("info", "Un nouveau code vient d'être envoyé.");
           
           afficher(req, resp, email);
       		break;
       		
		case "trouver":
			utilisateur = new Utilisateur();
			try {
				utilisateur.setEmail(req.getParameter("email"));
				
				utilisateur = utilisateurservice.trouver_compte_envoyer_code(utilisateur);
			
				req.getSession(true).setAttribute("emailAVerifier", utilisateur.getEmail());
				
				// a supprimer si on utilise le vrai verification par email
				req.getSession(false).setAttribute("code", utilisateur.getCodeVerification());
				
				resp.sendRedirect(req.getContextPath() + "/verification?action=changermotdepasse");
				
				return;
			} catch (UtilisateurException e) {
				// TODO Auto-generated catch block
				req.setAttribute("erreur", e.getMessage());
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			} catch (MessagingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				req.setAttribute("erreur","impossible d'envoyer le code de verification");
			}
			
			req.setAttribute("utilisateur", utilisateur);
			req.getRequestDispatcher("/WEB-INF/views/public/trouverCompte.jsp").forward(req, resp);
			break;
        }   	
        	
    }

    /** Récupère l'email stocké en session à l'inscription (null s'il n'y en a pas). */
    private String emailEnAttente(HttpServletRequest req) {
        HttpSession session = req.getSession(false);           // false : ne crée pas de session
        return (session == null) ? null : (String) session.getAttribute("emailAVerifier");
    }
    
    private String code(HttpServletRequest req) {
        HttpSession session = req.getSession(false);           // false : ne crée pas de session
        return (session == null) ? null : (String) session.getAttribute("code");
    }

    /** Affiche la page avec l'email partiellement masqué : j***@gmail.com */
    private void afficher(HttpServletRequest req, HttpServletResponse resp, String email)
            throws ServletException, IOException {
        int arobase = email.indexOf('@');
        String masque = (arobase > 1) ? email.charAt(0) + "***" + email.substring(arobase) : email;
        req.setAttribute("emailMasque", masque);
        
        //a supprimer si on verifie vraiement l'email
        req.setAttribute("info",  "Votre code de vérification est : " + code(req));
        
        req.getRequestDispatcher("WEB-INF/views/public/verification.jsp").forward(req, resp);
    }
}