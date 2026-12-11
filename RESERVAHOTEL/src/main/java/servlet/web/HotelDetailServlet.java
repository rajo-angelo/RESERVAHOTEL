package servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Hotel;
import service.HotelService;

import java.io.IOException;
import java.sql.SQLException;

import exception.HotelException;
import exception.ManagerException;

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
		
		String pathInfo = request.getPathInfo();
		int idHotel = 0;
		
		if(pathInfo != null && pathInfo.length()>1) {
			try {
				String idStr = pathInfo.substring(1);
				idHotel = Integer.parseInt(idStr);
			} catch (NumberFormatException e) {
				throw new ServletException(e);
			}
		}
		
		Hotel hotel = new Hotel();
		try {
			hotel.setId(idHotel);
			request.setAttribute("hotel", hotelservice.trouver(hotel));
			request.getRequestDispatcher("/WEB-INF/views/public/hotel-detail.jsp").forward(request, response);
		} catch (HotelException | ManagerException | SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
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
