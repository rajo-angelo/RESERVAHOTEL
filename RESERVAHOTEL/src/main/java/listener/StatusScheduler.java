package listener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import dao.ReservationDao;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Application Lifecycle Listener implementation class StatusScheduler
 *
 */
@WebListener
public class StatusScheduler implements ServletContextListener {
	private ScheduledExecutorService scheduler;
    /**
     * Default constructor. 
     */
    public StatusScheduler() {
        // TODO Auto-generated constructor stub
    }

	/**
     * @see ServletContextListener#contextInitialized(ServletContextEvent)
     */
    public void contextInitialized(ServletContextEvent sce)  { 
        ReservationDao dao = new ReservationDao();
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
        	try {
        		int a = dao.terminerReservationsPassees();
        		int b = dao.expirerReservationSansReponse(48);
        		if(a + b > 0 )	System.out.println("Status mis a jours : "+ a + " terminee(s), "+ b + " expiree(s)");
        	} catch(Exception e) {
        		e.printStackTrace();
        	}
        }, 0, 1, TimeUnit.HOURS);
    }

	/**
     * @see ServletContextListener#contextDestroyed(ServletContextEvent)
     */
    public void contextDestroyed(ServletContextEvent sce)  { 
         // TODO Auto-generated method stub
    	if (scheduler != null) scheduler.shutdownNow();
    }
	
}
