package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Hotel;
import model.Manager;
import model.Utilisateur;
import service.HotelService;

import java.io.IOException;
import java.sql.SQLException;

import exception.HotelException;
import exception.UtilisateurException;

/**
 * Servlet implementation class HotelServlet
 */
@WebServlet("/hotel/*")
public class HotelServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	private final HotelService hotelservice = new HotelService();
    /**
     * @see HttpServlet#HttpServlet()
     */
    public HotelServlet() {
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
			response.sendRedirect(request.getContextPath()+"/hotel/profil");
			
			return;
		}
		
		String[] segments = pathInfo.split("/");
		
		if(segments.length <2) {
			response.sendRedirect(request.getContextPath() + "/hotel/liste");
			return ;
		}
		
		switch(segments[1]) {
		
		case "creer":
	        request.getRequestDispatcher("/creerHotel.jsp").forward(request, response);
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
		
		case "creer":
			Hotel hotel = new Hotel();
			
			try {
				hotel.setNom(request.getParameter("nom"));
				hotel.setVille(request.getParameter("ville"));
				hotel.setAdresse(request.getParameter("adresse"));
		        HttpServletRequest req = (HttpServletRequest) request;

		        HttpSession session = req.getSession(false);
		        Integer utilisateurId = (Integer) session.getAttribute("utilisateurId"); 
		        Manager manager = new Manager();
		        manager.setId(utilisateurId);
		       
		        hotel.setManager(manager);
		        
				hotel.setDescription(request.getParameter("desrciption"));
				hotelservice.creerHotel(hotel);
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			} catch (UtilisateurException | HotelException e) {
				// TODO Auto-generated catch block
				request.setAttribute("hotel", hotel);
				request.setAttribute("message", e.getMessage());
				request.getRequestDispatcher("/creerHotel.jsp").forward(request, response);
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
