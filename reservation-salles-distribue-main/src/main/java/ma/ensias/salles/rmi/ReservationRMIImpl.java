package ma.ensias.salles.rmi;

import ma.ensias.salles.core.ReservationManager;
import ma.ensias.salles.model.Reservation;
import ma.ensias.salles.model.Salle;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ReservationRMIImpl extends UnicastRemoteObject implements ReservationRMI {

    private final ReservationManager manager;

    public ReservationRMIImpl() throws RemoteException {
        super();
        this.manager = ReservationManager.getInstance();
    }

    @Override
    public boolean reserver(int salleId, String user, String date, String hDebut, String hFin)
            throws RemoteException {
        return manager.reserver(salleId, user, date, hDebut, hFin);
    }

    @Override
    public List<Reservation> mesReservations(String user) throws RemoteException {
        return manager.getReservationsByUser(user);
    }

    @Override
    public boolean modifierReservation(int reservationId, int salleId, String date, String hDebut, String hFin)
            throws RemoteException {
        return manager.modifierReservation(reservationId, salleId, date, hDebut, hFin);
    }

    @Override
    public boolean annulerReservation(int reservationId) throws RemoteException {
        return manager.annulerReservation(reservationId);
    }

    @Override
    public boolean estDisponible(int salleId, String date, String hDebut, String hFin) throws RemoteException {
        return manager.estDisponible(salleId, date, hDebut, hFin);
    }

    @Override
    public List<Salle> getSallesDisponibles(String date, String hDebut, String hFin) throws RemoteException {
        return manager.getSallesDisponibles(date, hDebut, hFin);
    }
}
