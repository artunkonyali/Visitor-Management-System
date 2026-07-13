package api;

import db.User;
import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADMIN") // SECURITY: Only tokens containing the "ADMIN" group can access these!
public class UserResource {

    @GET
    public List<UserResponseDTO> getAllUsers() {
        // Fetch all users, but map them to the safe DTO before sending them to the frontend
        return User.<User>listAll().stream()
                .map(UserResponseDTO::from)
                .toList();
    }

    @POST
    @Transactional // Required for writing to the database
    public Response addUser(CreateUserRequest req) {
        // 1. Basic validation
        if (req.username() == null || req.password() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Kullanıcı adı ve şifre zorunludur.").build();
        }

        // 2. Prevent duplicate usernames
        if (User.count("username", req.username()) > 0) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("Bu kullanıcı adı zaten kullanılıyor.").build();
        }

        // 3. Map the Request DTO to a real Database Entity
        User user = new User();
        user.fullName = req.fullName();
        user.username = req.username();
        user.password = req.password(); // In a production app, you would hash this here!
        user.role = req.role();

        user.persist();

        // Return the safe DTO (with the new database ID) back to Svelte
        return Response.status(Response.Status.CREATED).entity(UserResponseDTO.from(user)).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional // Required for modifying the database
    public Response deleteUser(@PathParam("id") Long id) {
        boolean isDeleted = User.deleteById(id);

        if (isDeleted) {
            return Response.noContent().build(); // 204 No Content (Success)
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Kullanıcı bulunamadı.").build();
        }
    }
}