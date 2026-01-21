package ma.ensias.salles.ws.soap;

import com.sun.net.httpserver.HttpServer;

import javax.xml.ws.Endpoint;
import java.net.InetSocketAddress;
import ma.ensias.salles.config.Ports;

public class SoapServer {

    public static void main(String[] args) throws Exception {

        String host = "localhost";
        int port = Ports.SOAP_PORT; // use shared Ports constant
        String reservationContext = "/soap/reservation";
        String userContext = "/soap/user";
        String baseUrl = "http://" + host + ":" + port;

        // JDK built-in HTTP server (no auth by default)
        HttpServer server = HttpServer.create(new InetSocketAddress(host, port), 0);
        server.start();

        // Publish ReservationService
        Endpoint reservationEndpoint = Endpoint.create(new ReservationServiceImpl());
        reservationEndpoint.publish(server.createContext(reservationContext));

        // Publish UserService
        Endpoint userEndpoint = Endpoint.create(new UserServiceImpl());
        userEndpoint.publish(server.createContext(userContext));

        System.out.println("SOAP Server started at http://" + host + ":" + port);
        System.out.println("Reservation WSDL: " + baseUrl + reservationContext + "?wsdl");
        System.out.println("User WSDL: " + baseUrl + userContext + "?wsdl");
    }
}
