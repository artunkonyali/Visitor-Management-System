package api;

import db.User;
import io.smallrye.jwt.build.Jwt;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Arrays;
import java.util.HashSet;
import java.time.Duration;

@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {
    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        User user = User.find("username = ?1 and password = ?2",
                request.username(), request.password()).firstResult();

        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Geçersiz kullanıcı adı veya şifre").build();
        }

        String token = Jwt.issuer("cybersoft-vms")
                .upn(user.username)
                .groups(new HashSet<>(Arrays.asList(user.role)))
                .expiresIn(Duration.ofHours(5))
                .sign();

        return Response.ok(new LoginResponse(token, user.role, user.username)).build();
    }
}
