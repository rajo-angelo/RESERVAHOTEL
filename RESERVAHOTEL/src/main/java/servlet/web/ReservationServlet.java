package servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Chambre;
import model.Client;
import model.Hotel;
import model.Reservation;
import model.Utilisateur;
import service.ReservationService;

import java.io.IOException;
import java.sql.SQLException;

import exception.ChambreException;
import exception.HotelException;
import exception.ReservationException;
import exception.UtilisateurException;

/**
 * Servlet implementation class ReservationServlet
 */
@WebServlet("/reservation/creer")
public class ReservationServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private final ReservationService reservationservice = new ReservationService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ReservationServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		Reservation reservation = new Reservation();
		Chambre chambre = new Chambre();
		
		String idStr = request.getParameter("idChambre");
		int idChambre = Integer.parseInt(idStr);
		
        HttpSession session = request.getSession(false);
        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
        Client client = new Client();
		try {
			client.setId(utilisateur.getId());
			chambre.setId(idChambre);	
			reservation.setDateDepart(request.getParameter("depart"));
			reservation.setDateExpiration(request.getParameter("arrive"));
			reservation.setChambre(chambre);
			reservation.setClient(client);
			reservation =	reservationservice.AvantReservation(reservation);
			request.setAttribute("reservation", reservation);
			request.getRequestDispatcher("/WEB-INF/views/client/formulairereservation.jsp").forward(request, response);
			} catch (ChambreException | ReservationException | UtilisateurException e) {
				System.out.println("Erreur dans la recherche d'hotel : " + e.getMessage());
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			} 
		
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		Reservation reservation = new Reservation();
		Chambre chambre = new Chambre();	
		String idStr = request.getParameter("idChambre");
		
		
        HttpSession session = request.getSession(false);
        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
        Client client = new Client();
		try {
			int idChambre = Integer.parseInt(idStr);
			client.setId(utilisateur.getId());
			chambre.setId(idChambre);	
			reservation.setDateDepart(request.getParameter("depart"));
			reservation.setDateExpiration(request.getParameter("arrive"));
			reservation.setChambre(chambre);
			reservation.setClient(client);
			reservationservice.creer(reservation);
			request.setAttribute("message", "Reservation de chambre reussi!");
			request.getRequestDispatcher("/WEB-INF/views/client/formulairereservation.jsp").forward(request, response);
			System.out.println("RESERVATION REUSSI !");
			} catch (ChambreException | ReservationException | UtilisateurException e) {
				request.setAttribute("message", e.getMessage());
				request.setAttribute("reservation", reservation);
				System.out.println("Erreur dans la recherche d'hotel : " + e.getMessage());
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			}
		
		request.getRequestDispatcher("/WEB-INF/views/client/formulairereservation.jsp").forward(request, response);
	}

}
