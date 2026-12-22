package servlet.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Chambre;
import model.Hotel;
import model.Reservation;
import service.ChambreService;

import java.io.IOException;
import java.sql.SQLException;

import exception.ChambreException;
import exception.HotelException;
import exception.ManagerException;
import exception.PhotoException;
import exception.ReservationException;
import exception.UtilisateurException;

/**
 * Servlet implementation class ChambreServlet
 */
@WebServlet("/chambre")
public class ChambreServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private final ChambreService chambreservice = new ChambreService();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ChambreServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		// TODO Auto-generated method stub
		Chambre chambre = new Chambre();
		Reservation reservation = new Reservation();
		
		String idStr = request.getParameter("idChambre");
		
		if(idStr == null || idStr.isBlank()) {
			response.sendRedirect(request.getContextPath() + "/hotels");
			return;
		}
		
		int idChambre = Integer.parseInt(idStr);
		
		try {
			chambre.setId(idChambre);
			chambre = chambreservice.chambre_en_detail_dans_hotel(chambre);
		} catch (HotelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ChambreException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (PhotoException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (UtilisateurException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ManagerException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		boolean libre = true;
		
		try {
			reservation.setPersonnes(Integer.parseInt(request.getParameter("personnes")));
			libre = chambreservice.estDisponible(chambre, reservation);
		} catch (ReservationException e) {
			request.setAttribute("erreurPersonnes", e.getMessage());					
		} catch (SQLException e) {
			throw new ServletException(e);
		} catch(NumberFormatException e) {
			e.printStackTrace();
		} catch (ChambreException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		try {
				reservation.setDateDepart(request.getParameter("depart"));
				reservation.setDateExpiration(request.getParameter("arrivee"));
				libre = chambreservice.estDisponible(chambre, reservation);
			} catch (ReservationException e) {
				request.setAttribute("erreurDates", e.getMessage());				
			} catch (SQLException e) {
				throw new ServletException(e);
			} catch(NumberFormatException e) {
				e.printStackTrace();
			} catch (ChambreException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			System.out.println("TEST VERIFIER DISPONIBLE ");
			request.setAttribute("chambre", chambre);
			request.setAttribute("libre", libre);
			request.setAttribute("reservation", reservation);
			request.getRequestDispatcher("/WEB-INF/views/public/detail-chambre.jsp").forward(request, response);
		
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
