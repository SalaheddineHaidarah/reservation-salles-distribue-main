package ma.ensias.salles.rmi;

import ma.ensias.salles.model.Reservation;
import ma.ensias.salles.model.Salle;

import java.rmi.Naming;
import java.util.List;

public class RmiClient {

    public static void main(String[] args) {
        try {
            ReservationRMI service = (ReservationRMI) Naming.lookup(
                    "rmi://localhost:1099/ReservationService"
            );

            System.out.println("=== Test RMI Client ===\n");

            // Test 1: Check availability
            System.out.println("1. Checking availability for salle 1 on 2026-01-20 10:00-11:00:");
            boolean available = service.estDisponible(1, "2026-01-20", "10:00", "11:00");
            System.out.println("   Available: " + available);

            // Test 2: Get available salles
            System.out.println("\n2. Getting available salles for 2026-01-20 10:00-11:00:");
            List<Salle> salles = service.getSallesDisponibles("2026-01-20", "10:00", "11:00");
            for (Salle s : salles) {
                System.out.println("   - Salle " + s.getId() + " (" + s.getType() + ", " + s.getCapacite() + " pers.)");
            }

            // Test 3: Make a reservation
            System.out.println("\n3. Making reservation for salaheddine:");
            boolean ok1 = service.reserver(1, "salaheddine", "2026-01-20", "10:00", "11:00");
            System.out.println("   Reservation 1 (should be true): " + ok1);

            // Test 4: Try conflicting reservation
            System.out.println("\n4. Attempting conflicting reservation for Mohammed:");
            boolean ok2 = service.reserver(1, "Mohammed", "2026-01-20", "10:30", "11:30");
            System.out.println("   Reservation 2 (should be false - conflict): " + ok2);

            // Test 5: Get user reservations
            System.out.println("\n5. Getting reservations for salaheddine:");
            List<Reservation> mine = service.mesReservations("salaheddine");
            System.out.println("   Found " + mine.size() + " reservation(s):");
            for (Reservation r : mine) {
                System.out.println("   - ID " + r.getId() + ": salle " + r.getSalleId() + " " + r.getDate()
                        + " " + r.getHeureDebut() + "-" + r.getHeureFin());
            }

            System.out.println("\n=== RMI Client Test Complete ===");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
