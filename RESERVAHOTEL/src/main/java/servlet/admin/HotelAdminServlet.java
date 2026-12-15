package servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Hotel;
import service.HotelService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;

/**
 * Servlet implementation class HotelAdminServlet
 */
@WebServlet("/admin/hotels")
public class HotelAdminServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final HotelService hotelservice = new HotelService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public HotelAdminServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ArrayList<Hotel> hotels = new ArrayList<>();
		Hotel hotel = new Hotel();
		
		try {
			hotels = hotelservice.listeTousHotelsAvecManager();
		} catch (HotelException | SQLException | ManagerException  e) {
			e.printStackTrace();
		}
		
		try {
			
			hotel.setStatut(request.getParameter("statut"));
			System.out.println(hotel.getStatut());
			hotels = hotelservice.rechecher(hotel);
		} catch (HotelException | SQLException e) {
			e.printStackTrace();
		}
	
		request.setAttribute("hotels", hotels);
		request.getRequestDispatcher("/WEB-INF/views/admin/hotels.jsp").forward(request, response);
	
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		Hotel hotel = new Hotel();
		try {
			hotel.setId(Integer.parseInt(request.getParameter("id")));
			hotel.setStatut(request.getParameter("statut"));
			hotelservice.modifierHotel(hotel);
		} catch (NumberFormatException | HotelException | SQLException e) {
			// TODO Auto-generated catch block
			
		}
		response.sendRedirect(request.getContextPath()+"/admin/hotels");
	}

}
