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
@WebServlet("/manager/hotel")
public class HotelManagerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
     private final HotelService hotelservice = new HotelService();  
    /**
     * @see HttpServlet#HttpServlet()
     */
    public HotelManagerServlet() {
        super();
        // TODO Auto-generated constructor stub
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
			e.printStackTrace();
		}
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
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
