package servlet.utilisateur;

import jakarta.mail.MessagingException;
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
			response.sendRedirect(request.getContextPath()+"/home");
			
			return;
		}
		
		String[] segments = pathInfo.split("/");
		
		if(segments.length <2) {
			response.sendRedirect(request.getContextPath() + "/home");
			return ;
		}
		
		switch(segments[1]) {
		
		case "profil":
	        HttpServletRequest req = (HttpServletRequest) request;

	        HttpSession session = req.getSession(false);

	        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
	               
	        try {
	        	utilisateur =  utilisateurservice.trouver(utilisateur);
				request.setAttribute("utilisateur", utilisateur);
			} catch (UtilisateurException | SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			}
	        
	        request.getRequestDispatcher("/WEB-INF/views/utilisateur/profil.jsp").forward(request, response);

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
		
		if(pathInfo =="" || pathInfo=="/") {
			response.sendRedirect(request.getContextPath()+"/");
			
			return;
		}
		
		String[] segments = pathInfo.split("/");
		
		if(segments.length <2) {
			response.sendRedirect(request.getContextPath() + "/");
			return ;
		}
		
		Utilisateur utilisateur = new Utilisateur();
		switch(segments[1]) {	
		case "inscription":	
			utilisateur = new Utilisateur();
			try {
				utilisateur.setNom(request.getParameter("nom"));
				utilisateur.setEmail(request.getParameter("email"));
				utilisateur.setMotDePasse(request.getParameter("motdepasse"));
				
				utilisateur = utilisateurservice.inscrire(utilisateur, request.getParameter("confirme"));
			
				response.sendRedirect(request.getContextPath() + "/login");
			} catch (UtilisateurException e) {
				// TODO Auto-generated catch block
				request.setAttribute("utilisateur", utilisateur);
				request.setAttribute("message", e.getMessage());
				request.getRequestDispatcher("/WEB-INF/views/public/inscription.jsp").forward(request, response);
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			} catch (MessagingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			break;
			
			
		case "modifier":
			utilisateur = new Utilisateur();
			Utilisateur compte = moi(request,response);
			if(segments.length == 2) {
				try {
					utilisateur.setId(compte.getId());
					utilisateur.setNom(request.getParameter("nom"));
					utilisateur.setEmail(request.getParameter("email"));
					utilisateurservice.modifierProfil(utilisateur);
			        HttpSession session = request.getSession(false);
			    	
			        if(session !=null){
			            session.invalidate();
			        }
				      
			        response.sendRedirect(request.getContextPath() + "/login");
				} catch (UtilisateurException e) {
					// TODO Auto-generated catch block
					request.setAttribute("utilisateur", utilisateur);
					request.setAttribute("erreur", e.getMessage());
					request.getRequestDispatcher("/WEB-INF/views/utilisateur/profil.jsp").forward(request, response);
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					throw new ServletException(e);
				}
			}
			if(segments.length == 3) {
				try {
					utilisateur = compte;
					utilisateur.setMotDePasse(request.getParameter("ancien_mot_de_passe"));
					utilisateurservice.modifierMotDePasse(utilisateur,request.getParameter("nouveau_mot_de_passe"), request.getParameter("confirmation"));
			        HttpSession session = request.getSession(false);
			    	
			        if(session !=null){
			            session.invalidate();
			        }
				      
			        response.sendRedirect(request.getContextPath() + "/login");
				} catch (UtilisateurException e) {
					// TODO Auto-generated catch block
					request.setAttribute("utilisateur", utilisateur);
					request.setAttribute("erreur", e.getMessage());
					request.getRequestDispatcher("/WEB-INF/views/utilisateur/profil.jsp").forward(request, response);
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					throw new ServletException(e);
				}
			}
			break;
				
		default:
	
			break;
		}
	}
	
	private Utilisateur moi(HttpServletRequest request, HttpServletResponse response) {
		HttpSession session = request.getSession(false);
		Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
		return utilisateur;
	}

}
