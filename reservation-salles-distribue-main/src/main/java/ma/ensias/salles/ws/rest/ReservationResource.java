package ma.ensias.salles.ws.rest;

import ma.ensias.salles.core.ReservationManager;
import ma.ensias.salles.model.Reservation;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/reservations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationResource {

    private final ReservationManager manager = ReservationManager.getInstance();

    @POST
    public Response reserver(Reservation r) {
        boolean ok = manager.reserver(
                r.getSalleId(),
                r.getUtilisateur(),
                r.getDate(),
                r.getHeureDebut(),
                r.getHeureFin()
        );

        if (!ok) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"message\":\"La salle n'est pas disponible pour ce créneau\"}")
                    .build();
        }

        return Response.status(Response.Status.CREATED)
                .entity("{\"message\":\"Réservation créée avec succès\"}")
                .build();
    }

    @GET
    @Path("/user/{username}")
    public List<Reservation> mesReservations(@PathParam("username") String user) {
        return manager.getReservationsByUser(user);
    }

    @PUT
    @Path("/{id}")
    public Response modifierReservation(@PathParam("id") int id, Reservation r) {
        boolean ok = manager.modifierReservation(
                id,
                r.getSalleId(),
                r.getDate(),
                r.getHeureDebut(),
                r.getHeureFin()
        );

        if (!ok) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"message\":\"Impossible de modifier la réservation - créneau non disponible ou réservation non trouvée\"}")
                    .build();
        }

        return Response.ok()
                .entity("{\"message\":\"Réservation modifiée avec succès\"}")
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response annulerReservation(@PathParam("id") int id) {
        boolean ok = manager.annulerReservation(id);
        if (!ok) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"message\":\"Réservation non trouvée\"}")
                    .build();
        }
        return Response.ok()
                .entity("{\"message\":\"Réservation annulée avec succès\"}")
                .build();
    }
}
