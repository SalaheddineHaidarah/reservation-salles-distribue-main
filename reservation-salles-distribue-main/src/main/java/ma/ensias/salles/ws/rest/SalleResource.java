package ma.ensias.salles.ws.rest;

import ma.ensias.salles.core.ReservationManager;
import ma.ensias.salles.dao.SalleDAO;
import ma.ensias.salles.model.Salle;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/salles")
@Produces(MediaType.APPLICATION_JSON)
public class SalleResource {

    private final ReservationManager manager = ReservationManager.getInstance();
    private final SalleDAO salleDAO = new SalleDAO();

    /**
     * Check if a specific salle is available for the given date and time
     */
    @GET
    @Path("/disponible")
    public boolean estDisponible(@QueryParam("id") int id,
                                 @QueryParam("date") String date,
                                 @QueryParam("debut") String debut,
                                 @QueryParam("fin") String fin) {
        return manager.estDisponible(id, date, debut, fin);
    }

    /**
     * Get all salles
     */
    @GET
    public List<Salle> getAllSalles() {
        return salleDAO.findAll();
    }

    /**
     * Get all available salles for a given date and time slot
     */
    @GET
    @Path("/disponibles")
    public List<Salle> getSallesDisponibles(@QueryParam("date") String date,
                                            @QueryParam("debut") String debut,
                                            @QueryParam("fin") String fin) {
        return manager.getSallesDisponibles(date, debut, fin);
    }
}
