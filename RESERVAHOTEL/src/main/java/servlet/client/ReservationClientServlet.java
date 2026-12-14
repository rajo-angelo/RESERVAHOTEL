package servlet.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Client;
import model.Reservation;
import model.Utilisateur;
import service.ReservationService;

import java.io.IOException;
import java.sql.SQLException;


import exception.ReservationException;
import exception.UtilisateurException;

/**
 * Servlet implementation class ReservationClientServlet
 */
@WebServlet("/client/reservations")
public class ReservationClientServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private final ReservationService reservationservice = new ReservationService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ReservationClientServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.setCharacterEncoding("UTF-8");
		
		try {
			Client client = moi(request,response);
			request.setAttribute("reservations", reservationservice.monReservation(client));
		} catch (ReservationException | UtilisateurException e) {
			throw new ServletException(e);
			
		} catch( SQLException  e) {
			throw new ServletException(e);
		}

		
        request.getRequestDispatcher("/WEB-INF/views/client/monreservation.jsp").forward(request, response);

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
			response.sendRedirect(request.getContextPath() + "/client/reservations");
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		} catch (ReservationException e) {
			// TODO Auto-generated catch block
			throw new ServletException(e);
		}
	}
	
	private Client moi(HttpServletRequest request, HttpServletResponse response) throws UtilisateurException, IOException {
		HttpSession session = request.getSession(false);
		if(session == null ) {
			response.sendRedirect(request.getContextPath() + "/login");
		}
		Client client = new Client();
		client.setId(((Utilisateur) session.getAttribute("utilisateur")).getId());
		return client;
	}
	

}
