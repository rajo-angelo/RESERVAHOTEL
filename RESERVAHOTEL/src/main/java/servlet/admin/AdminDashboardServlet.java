package servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.HotelService;
import service.ReservationService;
import service.UtilisateurService;

import java.io.IOException;
import java.sql.SQLException;

import exception.HotelException;

/**
 * Servlet implementation class AdminDashboardServlet
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private final UtilisateurService utilisateurservice = new UtilisateurService();
	private final HotelService hotelservice = new HotelService();
	private ReservationService reservationservice = new ReservationService();
	
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AdminDashboardServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		try {
			request.setAttribute("nbrutilisateurs", utilisateurservice.nombreTotalUtilisateurs());
			request.setAttribute("nbrHotels", hotelservice.nombreTotalHotel());
			request.setAttribute("nbrHotelEnAttente", hotelservice.nombreHotelEnAttente());
			request.setAttribute("nbrReservations", reservationservice.nombreTotalReservations());
			request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
		} catch (SQLException | HotelException e) {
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

}
