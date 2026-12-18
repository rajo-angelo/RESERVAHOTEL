package servlet.manager;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Hotel;
import model.Manager;
import model.Reservation;
import model.Utilisateur;
import service.HotelService;
import service.ReservationService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

import exception.HotelException;
import exception.ManagerException;
import exception.ReservationException;
import exception.UtilisateurException;

/**
 * Servlet implementation class ReservationsManagerServlet
 */
@WebServlet("/manager/reservations")
public class ReservationsManagerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final ReservationService reservationservice = new ReservationService();
	private final HotelService hotelservice = new HotelService();
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ReservationsManagerServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		Reservation reservation = new Reservation();
    	Hotel hotel;
		hotel = monHotel(request,response);
		if (hotel == null) {
			response.sendRedirect(request.getContextPath() + "/manager/hotel");
		    return;
		}

		ArrayList<Reservation> reservations = new ArrayList<>();
		
		try {
			reservation.setStatut(request.getParameter("statut"));
			reservation = new Reservation(reservation.getStatut());
			reservations =	reservationservice.listeReservatonDansHotel(hotel,reservation);
			System.out.println("RESERVATION DANS MANAGER");
		} catch (ReservationException e) {
			// TODO Auto-generated catch block
			try {
				reservations = reservationservice.listeReservatonDansHotel(hotel);
				System.out.println("RESERVATION DANS MANAGER");
			} catch (ReservationException | SQLException e1) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			}
		}  catch( SQLException e) {
			throw new ServletException(e);
		}
		
		request.setAttribute("reservations", reservations);
		request.setAttribute("reservation", reservation);
		request.getRequestDispatcher("/WEB-INF/views/manager/reservations.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		Reservation reservation = new Reservation();
		
		try {
			reservation.setStatut(request.getParameter("action"));
			reservation.setId(Integer.parseInt(request.getParameter("id")));
			reservationservice.modifier(reservation);
			System.out.println(request.getParameter("action") + " de reservation");
			response.sendRedirect(request.getContextPath() + "/manager/reservations");
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		} catch (ReservationException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		}
	}
	
	private Hotel monHotel(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
	{
		try {
        HttpSession session = request.getSession(false);
        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
		Manager manager = new Manager();
		Hotel hotel = new Hotel();
		manager.setId(utilisateur.getId());
		hotel.setManager(manager);
			
		return hotelservice.trouver(hotel);
		}catch(  UtilisateurException | HotelException e) {
			response.sendRedirect("/login");;
		} catch(SQLException  e) {
			throw new ServletException(e);
		}
		return null;
	} 

}
