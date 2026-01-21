package ma.ensias.salles.core;

import ma.ensias.salles.model.Reservation;
import ma.ensias.salles.model.Salle;
import ma.ensias.salles.dao.SalleDAO;
import ma.ensias.salles.dao.ReservationDAO;
import ma.ensias.salles.socket.rt.NotificationServer;
import ma.ensias.salles.socket.rt.NotificationMessage;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ReservationManager {

    private static final ReservationManager instance = new ReservationManager();

    private final SalleDAO salleDAO = new SalleDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final List<ReservationListener> listeners = new CopyOnWriteArrayList<>();

    private ReservationManager() {
        // No in-memory reservations or idCounter
    }

    public static ReservationManager getInstance() {
        return instance;
    }

    public boolean estDisponible(int salleId, String date, String debut, String fin) {
        return reservationDAO.isAvailable(salleId, date, debut, fin);
    }

    public void addListener(ReservationListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners(String message) {
        for (ReservationListener l : listeners) {
            l.onReservationUpdate(message);
        }
    }

    public synchronized boolean reserver(int salleId, String user, String date, String debut, String fin) {
        if (!reservationDAO.isAvailable(salleId, date, debut, fin)) {
            return false;
        }
        boolean created = reservationDAO.createReservation(salleId, user, date, debut, fin);
        if (created) {
            NotificationMessage notif = new NotificationMessage(
                    "NEW_RESERVATION", salleId, date, debut, fin, user
            );
            NotificationServer.getInstance().broadcast(notif);

            String msg = "NEW_RESERVATION salle=" + salleId +
                    " date=" + date +
                    " " + debut + "-" + fin +
                    " user=" + user;
            notifyListeners(msg);
            return true;
        }
        return false;
    }

    public List<Reservation> getReservationsByUser(String user) {
        return reservationDAO.findByUser(user);
    }

    public List<Reservation> getReservations() {
        return reservationDAO.findAll();
    }

    public Salle getSalleById(int id) {
        for (Salle s : salleDAO.findAll()) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public List<Salle> getSallesDisponibles(String date, String hDebut, String hFin) {
        List<Salle> disponibles = new java.util.ArrayList<>();
        for (Salle s : salleDAO.findAll()) {
            if (estDisponible(s.getId(), date, hDebut, hFin)) {
                disponibles.add(s);
            }
        }
        return disponibles;
    }

    public boolean annulerReservation(int reservationId) {
        boolean deleted = reservationDAO.deleteById(reservationId);
        if (deleted) {
            notifyListeners("CANCEL_RESERVATION id=" + reservationId);
        }
        return deleted;
    }

    public synchronized boolean modifierReservation(int reservationId, int salleId, String date, String debut, String fin) {
        // Get current reservation to check ownership later if needed
        Reservation current = reservationDAO.findById(reservationId);
        if (current == null) {
            return false;
        }

        // Check if new slot is available (excluding current reservation)
        if (!reservationDAO.isAvailable(salleId, date, debut, fin, reservationId)) {
            return false;
        }

        boolean updated = reservationDAO.updateReservation(reservationId, salleId, date, debut, fin);
        if (updated) {
            NotificationMessage notif = new NotificationMessage(
                    "UPDATE_RESERVATION", salleId, date, debut, fin, current.getUtilisateur()
            );
            NotificationServer.getInstance().broadcast(notif);

            String msg = "UPDATE_RESERVATION id=" + reservationId +
                    " salle=" + salleId +
                    " date=" + date +
                    " " + debut + "-" + fin;
            notifyListeners(msg);
            return true;
        }
        return false;
    }

    public Reservation getReservationById(int id) {
        return reservationDAO.findById(id);
    }
}
