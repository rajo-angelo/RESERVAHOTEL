package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Client;
import model.Utilisateur;
import service.UtilisateurService;

import java.io.IOException;
import java.sql.SQLException;

import exception.UtilisateurException;



/**
 * Servlet implementation class UtilisateurServlet
 */
@WebServlet("/utilisateur/*")
public class UtilisateurServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private final UtilisateurService utilisateurservice = new UtilisateurService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public UtilisateurServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.setCharacterEncoding("UTF-8");
		
		
		String pathInfo = request.getPathInfo();
		if(pathInfo =="" || pathInfo=="/") {
			response.sendRedirect(request.getContextPath()+"/profil/profil");
			
			return;
		}
		
		String[] segments = pathInfo.split("/");
		
		if(segments.length <2) {
			response.sendRedirect(request.getContextPath() + "/client/liste");
			return ;
		}
		
		switch(segments[1]) {
		
		case "profil":
	        HttpServletRequest req = (HttpServletRequest) request;

	        HttpSession session = req.getSession(false);
	        Utilisateur utilisateur = new Utilisateur();
	        Integer utilisateurId = (Integer) session.getAttribute("utilisateurId");
	               
	        try {
	        	utilisateur.setId(utilisateurId); 
				request.setAttribute("utilisateur", utilisateurservice.trouver(utilisateur));
			} catch (UtilisateurException | SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	        request.getRequestDispatcher("/profil.jsp").forward(request, response);
			break;
			
			

			
		default:
	
			break;
		}
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.setCharacterEncoding("UTF-8");
		
		
		String pathInfo = request.getPathInfo();
		System.out.println("Ato avec "+ pathInfo);
		if(pathInfo =="" || pathInfo=="/") {
			response.sendRedirect(request.getContextPath()+"/");
			
			return;
		}
		
		String[] segments = pathInfo.split("/");
		
		if(segments.length <2) {
			response.sendRedirect(request.getContextPath() + "/");
			return ;
		}
		
		switch(segments[1]) {
		
		case "inscription":
			Utilisateur utilisateur = new Utilisateur();
			
			try {
				utilisateur.setNom(request.getParameter("nom"));
				utilisateur.setEmail(request.getParameter("email"));
				utilisateur.setMotDePasse(request.getParameter("motdepasse"));
				utilisateurservice.inscrire(utilisateur, request.getParameter("confirme"));
			} catch (UtilisateurException e) {
				// TODO Auto-generated catch block
				request.setAttribute("utilisateur", utilisateur);
				request.setAttribute("message", e.getMessage());
				request.getRequestDispatcher("/inscription.jsp").forward(request, response);
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			}
			break;
			
			
		case "login":
			try {
				utilisateurservice.login(request, response, request.getParameter("email"), request.getParameter("motdepasse"));
				response.sendRedirect(request.getContextPath() + "/home.jsp");
			} catch (UtilisateurException e) {
				// TODO Auto-generated catch block
				request.setAttribute("message", e.getMessage());
				request.setAttribute("email", request.getParameter("email"));
				request.getRequestDispatcher("/login.jsp").forward(request, response);
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			}
			break;
			
		case "logout":
	        HttpSession session = request.getSession(false);
	
	        if(session !=null){
	            session.invalidate();
	        }
		      
	        response.sendRedirect(request.getContextPath() + "/login.jsp");
			break;
			
		default:
	
			break;
		}
	}

}
