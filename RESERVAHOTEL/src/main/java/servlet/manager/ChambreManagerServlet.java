package servlet.manager;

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
import service.HotelService;

import java.io.IOException;
import java.sql.SQLException;

import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.UtilisateurException;

/**
 * Servlet implementation class MangerChambreServlet
 */
@WebServlet("/manager/chambre/*")
public class ChambreManagerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
      
	private final HotelService hotelservice = new HotelService();
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ChambreManagerServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.setCharacterEncoding("UTF-8");
		
    	Hotel hotel;
		try {
			hotel = monHotel(request,response);
	        if (hotel == null) {
	        	response.sendRedirect(request.getContextPath() + "/manager/hotel");
	            return;
	        }
		} catch (UtilisateurException | HotelException | ManagerException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		String pathInfo = request.getPathInfo();
		if(pathInfo =="" || pathInfo=="/") {
			response.sendRedirect(request.getContextPath()+"/manager/chambre/liste");
			
			return;
		}
		
		String[] segments = pathInfo.split("/");
		
		if(segments.length <2) {
			response.sendRedirect(request.getContextPath() + "/manager/chambre/liste");
			return ;
		}
		
		switch(segments[1]) {
		
		case "enregistrer":
	        request.getRequestDispatcher("/WEB-INF/views/manager/formChambre.jsp").forward(request, response);
			break;
			
		case "modifier":
			if(segments.length != 3) {
				response.sendRedirect(request.getContextPath()+"/manager/chambre/liste");
				return;
			}
			
			Chambre chambre = new Chambre();
			try {
				chambre.setId(Integer.parseInt(segments[2]));
				chambre = hotelservice.trouverChambre(chambre);
				request.setAttribute("chambre", chambre);
			} catch ( ChambreException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}	catch (NumberFormatException e) {
				throw new ServletException(e);
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			}
			
	        request.getRequestDispatcher("/WEB-INF/views/manager/formChambre.jsp").forward(request, response);
			break;
			
		case "liste":
			try {
				request.setAttribute("chambres", monHotel(request,response).getChambres());
			
			} catch (ManagerException | UtilisateurException | HotelException e) {
				// TODO Auto-generated catch block
				request.setAttribute("message", e.getMessage());
			} catch ( SQLException e) {
				throw new ServletException(e);
			}
			
	        request.getRequestDispatcher("/WEB-INF/views/manager/Chambre.jsp").forward(request, response);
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
		
		switch(segments[1]) {
		
		case "enregistrer":
			Chambre chambre = new Chambre();
			String idstr = request.getParameter("id");
			String statut = request.getParameter("active");
			try {
				chambre.setHotel(monHotel(request, response));
				chambre.setPrix(Double.parseDouble(request.getParameter("prix")));
				chambre.setType(request.getParameter("type"));
				chambre.setNom(request.getParameter("nom"));
				chambre.setDescription(request.getParameter("description"));
				chambre.setCapacite(Integer.parseInt(request.getParameter("capacite")));
				
				if( statut == null || statut.isBlank() ) {
					chambre.setStatut("non_disponible");
				} else {
					chambre.setStatut("disponible");
				}
				
				if( idstr == null || idstr.isBlank() || idstr.trim().equals("0")) {
					hotelservice.ajouterUnChambre(chambre);
				} else {
					chambre.setId(Integer.parseInt(idstr));
					hotelservice.modifierChambre(chambre);
				}
				
				response.sendRedirect(request.getContextPath()+"/manager/chambre/liste");
			
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			} catch (UtilisateurException | ChambreException | HotelException | ManagerException e) {
				// TODO Auto-generated catch block
				request.setAttribute("chambre", chambre);
				request.setAttribute("message", e.getMessage());
				request.getRequestDispatcher("/WEB-INF/views/manager/formChambre.jsp").forward(request, response);
			} catch (NumberFormatException e  ) {
				// TODO Auto-generated catch block
				request.setAttribute("chambre", chambre);
				request.setAttribute("message", "Prix et capacite doit etre des nombre");
				request.getRequestDispatcher("/WEB-INF/views/manager/formChambre.jsp").forward(request, response);
			}
			
			break;
			
			
			
		default:
	
			break;
		}
	}
	
	
	private Hotel monHotel(HttpServletRequest request, HttpServletResponse response) throws UtilisateurException, HotelException, ManagerException, SQLException 
	{
        HttpSession session = request.getSession(false);
        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
		Manager manager = new Manager();
		Hotel hotel = new Hotel();
		manager.setId(utilisateur.getId());
		hotel.setManager(manager);
		
		return hotelservice.trouver(hotel);
	}

}
