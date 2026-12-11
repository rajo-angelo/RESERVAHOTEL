package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Chambre;
import model.Hotel;
import model.Manager;
import model.Utilisateur;
import service.ChambreService;

import java.io.IOException;
import java.sql.SQLException;

import exception.ChambreException;
import exception.HotelException;
import exception.UtilisateurException;

/**
 * Servlet implementation class ChambreServlet
 */
@WebServlet("/chambre/*")
public class ChambreServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final ChambreService chambreservice = new ChambreService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ChambreServlet() {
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
			response.sendRedirect(request.getContextPath()+"/chambre/liste");
			
			return;
		}
		
		String[] segments = pathInfo.split("/");
		
		if(segments.length <2) {
			response.sendRedirect(request.getContextPath() + "/chambre/liste");
			return ;
		}
		
		switch(segments[1]) {
		
		case "creer":
	        request.getRequestDispatcher("/creerChambre.jsp").forward(request, response);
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
		
        HttpSession session = request.getSession(false);
        Utilisateur utilisateur =  (Utilisateur) session.getAttribute("utilisateur");
        Integer managerId = utilisateur.getId();
		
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
		
		switch(segments[1]) {
		
		case "creer":
			Chambre chambre = new Chambre();
			Manager manager = new Manager();
			Hotel hotel = new Hotel();
			try {
				manager.setId(managerId);
				hotel.setManager(manager);
				chambre.setHotel(hotel);
				chambre.setPrix(Double.parseDouble(request.getParameter("prix")));
				chambre.setType(request.getParameter("type"));
				chambre.setNom(request.getParameter("nom"));
				chambre.setDescription(request.getParameter("description"));
				chambre.setCapacite(Integer.parseInt(request.getParameter("capacite")));
				chambreservice.ajouter(chambre);
			
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			} catch (UtilisateurException | ChambreException | HotelException e) {
				// TODO Auto-generated catch block
				request.setAttribute("chambre", chambre);
				request.setAttribute("message", e.getMessage());
				request.getRequestDispatcher("/creerChambre.jsp").forward(request, response);
			} catch (NumberFormatException e  ) {
				// TODO Auto-generated catch block
				request.setAttribute("chambre", chambre);
				request.setAttribute("message", "Prix et capacite doit etre des nombre");
				request.getRequestDispatcher("/creerChambre.jsp").forward(request, response);
			}
			
			break;
			
			
		case "logout":
	       
	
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
