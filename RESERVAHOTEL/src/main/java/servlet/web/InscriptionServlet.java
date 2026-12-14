package servlet.web;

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
 * Servlet implementation class InscriptionServlet
 */
@WebServlet("/inscription")
public class InscriptionServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private final UtilisateurService utilisateurservice = new UtilisateurService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public InscriptionServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub        
        request.getRequestDispatcher("/WEB-INF/views/public/inscription.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		Utilisateur utilisateur = new Utilisateur();
		utilisateur = new Utilisateur();
		try {
			utilisateur.setRole(request.getParameter("role"));
			utilisateur.setNom(request.getParameter("nom"));
			utilisateur.setEmail(request.getParameter("email"));
			utilisateur.setMotDePasse(request.getParameter("motdepasse"));
			utilisateurservice.inscrire(utilisateur, request.getParameter("confirme"));
			response.sendRedirect(request.getContextPath() + "/login");
		} catch (UtilisateurException e) {
			// TODO Auto-generated catch block
			request.setAttribute("utilisateur", utilisateur);
			request.setAttribute("erreur", e.getMessage());
			request.getRequestDispatcher("/WEB-INF/views/public/inscription.jsp").forward(request, response);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		}
	}

}
