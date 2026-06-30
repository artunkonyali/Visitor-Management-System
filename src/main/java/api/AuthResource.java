package api;

import db.User;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {
    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        // Look up the user in the database
        User user = User.find("username = ?1 and password = ?2",
                request.username(), request.password()).firstResult();

        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Geçersiz kullanıcı adı veya şifre").build();
        }

        return Response.ok(user).build();
    }
}
