package servlet.manager;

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
import exception.ManagerException;
import exception.UtilisateurException;

/**
 * Servlet implementation class HotelManagerServlet
 */
@WebServlet("/manager/hotel/*")
public class HotelManagerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
     private final HotelService hotelservice = new HotelService();  
    /**
     * @see HttpServlet#HttpServlet()
     */
    public HotelManagerServlet() {
        super();
        // TODO Auto-generated constructo	r stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		try {
			request.setAttribute("hotel", monHotel(request,response));
			request.getRequestDispatcher("/WEB-INF/views/manager/formHotel.jsp").forward(request, response);
		} catch (UtilisateurException | HotelException | ManagerException | SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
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
			
			case "enregistrer":
				Hotel hotel = new Hotel();
				String idstr = request.getParameter("id");
				try {
					hotel.setNom(request.getParameter("nom"));
					hotel.setVille(request.getParameter("ville"));
					hotel.setAdresse(request.getParameter("adresse"));	
					
			        Manager manager = moi(request,response);		       
			        hotel.setManager(manager);		        
					hotel.setDescription(request.getParameter("description"));				
					if( idstr == null || idstr.isBlank() || idstr.trim().equals("0")) {
						hotel.setStatut("non_valide");
						hotelservice.creerHotel(hotel);
					} else {
						hotel.setId(Integer.parseInt(idstr));
						hotelservice.modifierHotel(hotel);
					}

				} catch (SQLException e) {
					// TODO Auto-generated catch block
					throw new ServletException(e);
				} catch (UtilisateurException | HotelException | ManagerException e) {
					// TODO Auto-generated catch block
					request.setAttribute("hotel", hotel);
					request.setAttribute("erreur", e.getMessage());
					request.getRequestDispatcher("/WEB-INF/views/manager/formHotel.jsp").forward(request, response);
				} 
				
				break;
				
				
			default:
		
				break;
			}
	}
	
	private Hotel monHotel(HttpServletRequest request, HttpServletResponse response) throws UtilisateurException, HotelException, ManagerException, SQLException 
	{
		Manager manager = moi(request,response);		
		Hotel hotel = new Hotel();
		hotel.setManager(manager);
		
		return hotelservice.trouver(hotel);
	}
	
	private Manager moi(HttpServletRequest request, HttpServletResponse response) throws UtilisateurException, ManagerException {
		HttpSession session = request.getSession(false);
		Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
		Manager manager = new Manager();
		manager.setId(utilisateur.getId());
		manager.setRole(utilisateur.getRole());
		manager.setNom(utilisateur.getNom());
		manager.setEmail(utilisateur.getEmail());
		return manager;
	}
}
