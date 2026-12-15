package servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Utilisateur;
import service.UtilisateurService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

import exception.UtilisateurException;

/**
 * Servlet implementation class UtilisateurAdminServlet
 */
@WebServlet("/admin/utilisateurs")
public class UtilisateurAdminServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final UtilisateurService utilisateurservice = new UtilisateurService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public UtilisateurAdminServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		ArrayList<Utilisateur> utilisateurs = new ArrayList<>();
		Utilisateur utilisateur = new Utilisateur();
		
		try {
			utilisateurs = utilisateurservice.liste();
		} catch (SQLException | UtilisateurException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		try {
				utilisateur.setRole(request.getParameter("role"));
				utilisateurs = utilisateurservice.rechercher(utilisateur);
				
		} catch (UtilisateurException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		request.setAttribute("utilisateurs", utilisateurs);
		request.getRequestDispatcher("/WEB-INF/views/admin/utilisateurs.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
