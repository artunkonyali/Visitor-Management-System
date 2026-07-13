    package api;

    import db.Personnel;
    import jakarta.annotation.security.RolesAllowed;
    import jakarta.transaction.Transactional;
    import jakarta.ws.rs.Consumes;
    import jakarta.ws.rs.GET;
    import jakarta.ws.rs.POST;
    import jakarta.ws.rs.DELETE;
    import jakarta.ws.rs.Path;
    import jakarta.ws.rs.PathParam;
    import jakarta.ws.rs.Produces;
    import jakarta.ws.rs.core.MediaType;
    import jakarta.ws.rs.core.Response;
    import db.Visitor;
    import java.util.List;
    //resource is used instead of controller on the common literature
    @Path("/api/personnel")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"ADMIN", "RECEPT"})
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
            newPerson.email = dto.email();

            // Save using Panache
            newPerson.persist();

            return Response.status(Response.Status.CREATED).entity(newPerson).build();
        }
        @DELETE
        @Path("/{id}")
        @Transactional
        public Response deletePersonnel(@PathParam("id") Long id) {

            //check if has children
            long activeVisitors = Visitor.count("host.id", id);
            if (activeVisitors > 0) {
                // 409 conflict
                return Response.status(Response.Status.CONFLICT)
                        .entity("İşlem Reddedildi: Bu personelin sistemde kayıtlı ziyaretçileri bulunmaktadır. " +
                                "Lütfen önce ziyaretçi kayıtlarını silin veya güncelleyin.")
                        .build();
            }
            boolean deleted = Personnel.deleteById(id);

            if (deleted) {
                return Response.noContent().build(); // 204 Success, no content to return
            }
            return Response.status(Response.Status.NOT_FOUND).build(); // 404 If ID wasn't found
        }
    }

