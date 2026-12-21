package servlet.web;

import jakarta.mail.search.RecipientStringTerm;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Utilisateur;
import service.UtilisateurService;

import java.io.IOException;
import java.sql.SQLException;

import exception.UtilisateurException;

/**
 * Servlet implementation class LoginServlet
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	private final UtilisateurService utilisateurservice = new UtilisateurService();
    
    /**
     * @see HttpServlet#HttpServlet()
     */
    public LoginServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.setCharacterEncoding("UTF-8");
		String action = request.getParameter("action");
		
		if(action != null && !action.isBlank() && action.equals("oublier")) {
			request.getRequestDispatcher("/WEB-INF/views/public/trouverCompte.jsp").forward(request, response);
			return;
		}
	    request.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.setCharacterEncoding("UTF-8");
	
		try {
			Utilisateur utilisateur = utilisateurservice.login(request.getParameter("email"), request.getParameter("motdepasse"));
            HttpSession session = request.getSession();
            request.changeSessionId(); 
            Utilisateur u = new Utilisateur();
            u.setId(utilisateur.getId());
            u.setNom(utilisateur.getNom());
            u.setEmail(utilisateur.getEmail());
            u.setRole(utilisateur.getRole());
            u.setVerification(utilisateur.estVerifiee()?"verifiee":"non_verifiee");
           
            
            if(u.estVerifiee()) {
            	session.setAttribute("utilisateur", u);
            	session.setMaxInactiveInterval(30 * 60); 
            	response.sendRedirect(request.getContextPath() + "/home");
            } else {
    			request.getSession(true).setAttribute("emailAVerifier", utilisateur.getEmail());
    			
    			request.getSession(false).setAttribute("code", utilisateur.getCodeVerification() );
    			response.sendRedirect(request.getContextPath() + "/verification");
            }
			return;
		} catch (UtilisateurException e) {
			// TODO Auto-generated catch block
			request.setAttribute("erreur", e.getMessage());
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		}
		
		request.setAttribute("email", request.getParameter("email"));
		request.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(request, response);
	}

}
