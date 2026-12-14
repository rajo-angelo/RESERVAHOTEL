package servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.HotelService;

import java.io.IOException;
import java.sql.SQLException;

import exception.HotelException;

/**
 * Servlet implementation class HomeServlet
 */
@WebServlet(urlPatterns = {"","/home"})
public class HomeServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	private final HotelService hotelservice = new HotelService();
    /**
     * @see HttpServlet#HttpServlet()
     */
    public HomeServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		try {
			request.setAttribute("hotels", hotelservice.rechecherHotelDisponible());
			
		} catch (HotelException e) {
			// TODO Auto-generated catch block
			request.setAttribute("message", e.getMessage());
		} catch( SQLException e) {
			throw new ServletException(e);
		}

		request.getRequestDispatcher("WEB-INF/views/public/home.jsp").forward(request, response);

	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
