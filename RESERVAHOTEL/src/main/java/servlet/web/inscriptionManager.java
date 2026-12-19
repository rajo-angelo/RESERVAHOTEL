package servlet.web;

import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Utilisateur;
import service.UtilisateurService;

import java.io.IOException;
import java.sql.SQLException;

import exception.UtilisateurException;

/**
 * Servlet implementation class inscriptionManager
 */
@WebServlet("/partenaire/inscription")
public class inscriptionManager extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final UtilisateurService utilisateurservice = new UtilisateurService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public inscriptionManager() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub        
        request.getRequestDispatcher("/WEB-INF/views/public/inscriptionPartenaire.jsp").forward(request, response);
	}
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		Utilisateur utilisateur = new Utilisateur();
		utilisateur = new Utilisateur();
		try {
			utilisateur.setRole(request.getParameter("role"));
			utilisateur.setNom(request.getParameter("nom"));
			utilisateur.setEmail(request.getParameter("email"));
			utilisateur.setMotDePasse(request.getParameter("motdepasse"));
			utilisateur = utilisateurservice.inscrire(utilisateur, request.getParameter("confirmation"));
			
			request.getSession(true).setAttribute("emailAVerifier", utilisateur.getEmail());
			response.sendRedirect(request.getContextPath() + "/verification");
			
			return;
		} catch (UtilisateurException e) {
			// TODO Auto-generated catch block
			request.setAttribute("erreur", e.getMessage());	
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			request.setAttribute("erreur", "Impossible d'envoyer le code confirmation veauiller reessayer plus tard");
		}
		request.setAttribute("utilisateur", utilisateur);
		request.getRequestDispatcher("/WEB-INF/views/public/inscriptionPartenaire.jsp").forward(request, response);
	}

}
