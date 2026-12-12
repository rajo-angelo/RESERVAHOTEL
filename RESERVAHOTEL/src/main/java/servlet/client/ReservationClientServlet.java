package servlet.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Client;
import model.Utilisateur;
import service.ReservationService;

import java.io.IOException;
import java.sql.SQLException;


import exception.ReservationException;
import exception.UtilisateurException;

/**
 * Servlet implementation class ReservationClientServlet
 */
@WebServlet("/client/reservation/*")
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
		
		
		String pathInfo = request.getPathInfo();
		if(pathInfo =="" || pathInfo=="/") {
			response.sendRedirect(request.getContextPath()+"client/resevation/liste");
			
			return;
		}
		
		String[] segments = pathInfo.split("/");
		
		if(segments.length <2) {
			response.sendRedirect(request.getContextPath() + "client/reservation/liste");
			return ;
		}
		
		switch(segments[1]) {
		
			
		case "liste":
		
			try {
				Client client = moi(request,response);
				System.out.println("Id client actifs : "+ client.getId());
				request.setAttribute("reservations", reservationservice.monReservation(client));
			} catch (ReservationException | UtilisateurException e) {
				throw new ServletException(e);
				
			} catch( SQLException  e) {
				throw new ServletException(e);
			}
	
			
	        request.getRequestDispatcher("/WEB-INF/views/client/monreservation.jsp").forward(request, response);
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
		doGet(request, response);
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
