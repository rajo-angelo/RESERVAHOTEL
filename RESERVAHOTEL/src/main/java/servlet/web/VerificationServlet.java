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
import service.InscriptionService;


@WebServlet("/verification")
public class VerificationServlet extends HttpServlet {

    private final InscriptionService service = new InscriptionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = emailEnAttente(req);
        if (email == null) {                                   
            resp.sendRedirect(req.getContextPath() + "/inscription");
            return;
        }
        afficher(req, resp, email);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String email = emailEnAttente(req);
        if (email == null) {
            resp.sendRedirect(req.getContextPath() + "/inscription");
            return;
        }

        String action = req.getParameter("action");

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
        
        	
        	break;
        }
    }

    /** Récupère l'email stocké en session à l'inscription (null s'il n'y en a pas). */
    private String emailEnAttente(HttpServletRequest req) {
        HttpSession session = req.getSession(false);           // false : ne crée pas de session
        return (session == null) ? null : (String) session.getAttribute("emailAVerifier");
    }

    /** Affiche la page avec l'email partiellement masqué : j***@gmail.com */
    private void afficher(HttpServletRequest req, HttpServletResponse resp, String email)
            throws ServletException, IOException {
        int arobase = email.indexOf('@');
        String masque = (arobase > 1) ? email.charAt(0) + "***" + email.substring(arobase) : email;
        req.setAttribute("emailMasque", masque);
        req.getRequestDispatcher("WEB-INF/views/public/verification.jsp").forward(req, resp);
    }
}