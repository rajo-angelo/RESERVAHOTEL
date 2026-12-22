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

import exception.HotelException;
import exception.ManagerException;
import exception.ReservationException;

/**
 * Servlet implementation class HotelDetailServlet
 */
@WebServlet("/hotels/*")
public class HotelDetailServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	private final HotelService hotelservice = new HotelService();
    /**
     * @see HttpServlet#HttpServlet()
     */
    public HotelDetailServlet() {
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
		
		String idStr = request.getParameter("idHotel");
		
		if(idStr == null || idStr.isBlank()) {
			response.sendRedirect(request.getContextPath() + "/hotels");
			return;
		}
		
		int idHotel = Integer.parseInt(idStr);
		
		try {
			hotel.setId(idHotel);
			hotel = hotelservice.trouverValideAveChambreDisponible(hotel);
		} catch (HotelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
		try {
			reservation.setPersonnes(Integer.parseInt(request.getParameter("personnes")));
			hotel = hotelservice.trouverChambreDisponibleDanshotel(hotel, reservation);	
		} catch (ReservationException | HotelException e) {
			e.printStackTrace();				
		} catch (SQLException e) {
			throw new ServletException(e);
		} catch(NumberFormatException e) {
			e.printStackTrace();
		}

		try {
				reservation.setDateDepart(request.getParameter("depart"));
				reservation.setDateExpiration(request.getParameter("arrive"));

				hotel = hotelservice.trouverChambreDisponibleDanshotel(hotel, reservation);	
				
			} catch (HotelException e) {
				// TODO Auto-generated catch block
				request.setAttribute("message", e.getMessage());
			} catch( SQLException e) {
				throw new ServletException(e);
			} catch (ReservationException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		
			request.setAttribute("hotel", hotel);
			request.setAttribute("reservation", reservation);
			request.getRequestDispatcher("/WEB-INF/views/public/hotel-detail.jsp").forward(request, response);
		
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
