package servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Hotel;
import model.Reservation;
import service.HotelService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;

import exception.HotelException;
import exception.ManagerException;
import exception.ReservationException;

/**
 * Servlet implementation class ListeHotelServlet
 */
@WebServlet("/hotels")
public class ListeHotelServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private final HotelService hotelservice = new HotelService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ListeHotelServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		Reservation reservation = new Reservation();
		Hotel hotel = new Hotel();
		ArrayList<Hotel> hotels = new ArrayList<>();
		String ville = request.getParameter("ville");
		try {
		
			try {
				reservation.setDateDepart(request.getParameter("depart"));
				reservation.setDateExpiration(request.getParameter("arrive"));
				hotel.setVille(ville);
				hotels = hotelservice.rechecherHotelDisponible(hotel, reservation);
				System.out.println("Dans le recherche filter page hotels :"+ request.getParameter("arrive"));
				
			} catch (ReservationException e) {
				if(ville !=null && !ville.isBlank())	{
					hotel.setVille(request.getParameter("ville"));
					hotels = hotelservice.rechecherHotelDisponible(hotel);
				} else hotels = hotelservice.rechecherHotelDisponible();
				
			}
		
		}	catch( HotelException e) {
			throw new ServletException(e);
		}
		catch( SQLException e) {
			throw new ServletException(e);
		}
		
		request.setAttribute("hotels", hotels);
		request.setAttribute("reservation", reservation);
		request.getRequestDispatcher("/WEB-INF/views/public/Hotels.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
