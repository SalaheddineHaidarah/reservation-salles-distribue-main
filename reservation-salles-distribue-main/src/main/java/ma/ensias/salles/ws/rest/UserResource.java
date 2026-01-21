package ma.ensias.salles.ws.rest;

import ma.ensias.salles.dao.UserDAO;
import ma.ensias.salles.model.User;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Optional;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Authenticate a user
     * POST /api/users/authenticate
     * Body: { "username": "...", "password": "..." }
     */
    @POST
    @Path("/authenticate")
    public Response authenticate(LoginRequest request) {
        if (request == null || request.username == null || request.password == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Username and password required")
                    .build();
        }

        boolean valid = userDAO.validateCredentials(request.username, request.password);
        if (valid) {
            Optional<User> userOpt = userDAO.findByUsername(request.username);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                return Response.ok(new AuthResponse(true, user.getRole())).build();
            }
        }

        return Response.ok(new AuthResponse(false, null)).build();
    }

    /**
     * Register a new user
     * POST /api/users/register
     * Body: { "username": "...", "password": "..." }
     */
    @POST
    @Path("/register")
    public Response register(LoginRequest request) {
        if (request == null || request.username == null || request.password == null ||
                request.username.isEmpty() || request.password.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Username and password required")
                    .build();
        }

        if (userDAO.findByUsername(request.username).isPresent()) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("User already exists")
                    .build();
        }

        User user = new User();
        user.setUsername(request.username);
        user.setPassword(request.password);
        user.setRole("USER");

        boolean created = userDAO.create(user);
        if (created) {
            return Response.status(Response.Status.CREATED).build();
        }

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Failed to create user")
                .build();
    }

    /**
     * Check if user exists
     * GET /api/users/{username}/exists
     */
    @GET
    @Path("/{username}/exists")
    public Response userExists(@PathParam("username") String username) {
        boolean exists = userDAO.findByUsername(username).isPresent();
        return Response.ok(exists).build();
    }

    // Inner class for login request
    public static class LoginRequest {
        public String username;
        public String password;
    }

    // Inner class for authentication response
    public static class AuthResponse {
        public boolean success;
        public String role;

        public AuthResponse() {}

        public AuthResponse(boolean success, String role) {
            this.success = success;
            this.role = role;
        }
    }
}

