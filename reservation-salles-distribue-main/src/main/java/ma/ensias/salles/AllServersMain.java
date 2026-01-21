package ma.ensias.salles;

import ma.ensias.salles.rmi.RmiServer;
import ma.ensias.salles.socket.rt.NotificationServer;
import ma.ensias.salles.ws.rest.RestServer;
import ma.ensias.salles.ws.soap.SoapServer;

/**
 * Main class to start all servers at once for easy testing.
 * Starts: REST Server, SOAP Server, RMI Server, Notification Server
 */
public class AllServersMain {

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║  Système Distribué de Réservation de Salles de Réunion         ║");
        System.out.println("║  Starting All Servers...                                       ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

        // Start Notification Server (TCP Sockets) in background
        Thread notificationThread = new Thread(() -> {
            System.out.println("[NotificationServer] Starting on port 9100...");
            NotificationServer.getInstance().run();
        }, "NotificationServer");
        notificationThread.setDaemon(true);
        notificationThread.start();

        // Start RMI Server in background
        Thread rmiThread = new Thread(() -> {
            System.out.println("[RMI Server] Starting on port 1099...");
            RmiServer.main(new String[]{});
        }, "RMIServer");
        rmiThread.setDaemon(true);
        rmiThread.start();

        // Start SOAP Server in background
        Thread soapThread = new Thread(() -> {
            System.out.println("[SOAP Server] Starting on port 8082...");
            try {
                SoapServer.main(new String[]{});
            } catch (Exception e) {
                System.err.println("[SOAP Server] Error: " + e.getMessage());
            }
        }, "SOAPServer");
        soapThread.setDaemon(true);
        soapThread.start();

        // Give other servers a moment to start
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {}

        // Start REST Server (blocking - main server)
        System.out.println("[REST Server] Starting on port 8081...");
        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║  All servers are starting. Available endpoints:                ║");
        System.out.println("╠════════════════════════════════════════════════════════════════╣");
        System.out.println("║  REST API:      http://localhost:8081/api/                     ║");
        System.out.println("║  SOAP WSDL:     http://localhost:8082/soap/reservation?wsdl    ║");
        System.out.println("║  RMI:           rmi://localhost:1099/ReservationService        ║");
        System.out.println("║  Notifications: TCP socket on port 9100                        ║");
        System.out.println("╠════════════════════════════════════════════════════════════════╣");
        System.out.println("║  Press Ctrl+C to stop all servers                              ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

        RestServer.main(new String[]{});
    }
}

