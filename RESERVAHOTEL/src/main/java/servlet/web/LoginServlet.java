package servlet.web;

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
		System.out.print("Ato min'ny login");
	    request.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.setCharacterEncoding("UTF-8");
	
		try {
			utilisateurservice.login(request, response, request.getParameter("email"), request.getParameter("motdepasse"));
			response.sendRedirect(request.getContextPath() + "/home");
		} catch (UtilisateurException e) {
			// TODO Auto-generated catch block
			request.setAttribute("message", e.getMessage());
			request.setAttribute("email", request.getParameter("email"));
			request.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(request, response);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		}
	}

}
