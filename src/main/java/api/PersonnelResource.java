package api;

import db.Personnel;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
//resource is used instead of controller on the common literature
@Path("/api/personnel")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PersonnelResource {

    // GET: Retrieve all personnel from the PostgreSQL container
    @GET
    public List<Personnel> getAllPersonnel() {
        return Personnel.listAll();
    }

    // POST: Add a new employee to the database
    @POST
    @Transactional
    public Response addPersonnel(PersonnelDTO dto) {
        Personnel newPerson = new Personnel();
        newPerson.fullName = dto.fullName();
        newPerson.department = dto.department();
        newPerson.title = dto.title();

        // Save using Panache
        newPerson.persist();

        return Response.status(Response.Status.CREATED).entity(newPerson).build();
    }
}