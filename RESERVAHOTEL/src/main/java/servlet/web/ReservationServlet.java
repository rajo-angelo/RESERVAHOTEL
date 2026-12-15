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
import service.HotelService;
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
	private final HotelService hotelservice = new HotelService();       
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
		Reservation reservation = new Reservation(true);
		Chambre chambre = new Chambre();
		
		String idStr = request.getParameter("idChambre");
		
		
        HttpSession session = request.getSession(false);
        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
        Client client = new Client();
        
		try {
			int idChambre = Integer.parseInt(idStr);
			chambre.setId(idChambre);	
			chambre = hotelservice.trouverChambreEnDetail(chambre);
			reservation.setChambre(chambre);
			client.setId(utilisateur.getId());
			reservation.setClient(client);
//			reservation.setPersonnes(Integer.parseInt(request.getParameter("personnes")));
			reservation.setDateDepart(request.getParameter("depart"));
			reservation.setDateExpiration(request.getParameter("arrive"));
			reservation =	reservationservice.AvantReservation(reservation);
			request.setAttribute("reservation", reservation);
			request.getRequestDispatcher("/WEB-INF/views/client/formulairereservation.jsp").forward(request, response);
			} catch (ChambreException | ReservationException | UtilisateurException | HotelException e) {
				request.setAttribute("reservation", reservation);
				request.setAttribute("erreur", e.getMessage());
				request.getRequestDispatcher("/WEB-INF/views/client/formulairereservation.jsp").forward(request, response);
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
		Reservation reservation = new Reservation(true);
		Chambre chambre = new Chambre();	
		String idStr = request.getParameter("idChambre");
		
		
        HttpSession session = request.getSession(false);
        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
        Client client = new Client();
		try {
			int idChambre = Integer.parseInt(idStr);
			chambre.setId(idChambre);
			chambre = hotelservice.trouverChambreEnDetail(chambre);
			reservation.setChambre(chambre);
			client.setId(utilisateur.getId());
			reservation.setClient(client);
			chambre.setId(idChambre);	
//			reservation.setPersonnes(Integer.parseInt(request.getParameter("personnes")));
			reservation.setDateDepart(request.getParameter("depart"));
			reservation.setDateExpiration(request.getParameter("arrive"));
			reservationservice.creer(reservation);
			reservation =	reservationservice.AvantReservation(reservation);
			System.out.println(reservation.getChambre().getHotel().getNom());
			request.setAttribute("succes", "reservation reussi, veuiller attendre le menager pour confirmer !");
			request.setAttribute("reservation", reservation);
			request.getRequestDispatcher("/WEB-INF/views/client/formulairereservation.jsp").forward(request, response);
			} catch (ChambreException | ReservationException | UtilisateurException | HotelException e) {
				request.setAttribute("erreur", e.getMessage());
				request.setAttribute("reservation", reservation);
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new ServletException(e);
			}
		
		request.getRequestDispatcher("/WEB-INF/views/client/formulairereservation.jsp").forward(request, response);
	}

}
