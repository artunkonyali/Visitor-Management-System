package api;

import db.Personnel;
import db.Visitor;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.util.List;

@Path("/api/visitors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VisitorResource {

    // GET: Fetch all visitors currently inside the building (Live Tracking)
    @GET
    @Path("/active")
    public List<Visitor> getActiveVisitors() {
        return Visitor.list("isInside", true);
    }

    // POST: Check-in a new visitor
    @POST
    @Transactional
    public Response checkInVisitor(VisitorDTO dto) {
        // Find the host personnel from the database using the foreign key ID
        Personnel host = Personnel.findById(dto.hostId());
        if (host == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Hata: Personel bulunamadı!").build();
        }

        Visitor visitor = new Visitor();
        visitor.fullName = dto.fullName();
        visitor.host = host;
        visitor.entryTime = LocalDateTime.now();
        visitor.isInside = true;

        visitor.persist();
        return Response.status(Response.Status.CREATED).entity(visitor).build();
    }

    // PUT: Check-out a visitor (Runs asynchronously on a lightweight Java 21 Virtual Thread)
    @PUT
    @Path("/{id}/checkout")
    @Transactional
    @RunOnVirtualThread
    public Response checkOutVisitor(@PathParam("id") Long id) {
        Visitor visitor = Visitor.findById(id);
        if (visitor == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        visitor.exitTime = LocalDateTime.now();
        visitor.isInside = false;

        // Simulating a background file/audit logging delay without clogging the OS threads
        try {
            Thread.sleep(50);
            System.out.println("Ziyaretçi çıkış günlüğü kaydedildi: " + visitor.fullName);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return Response.ok(visitor).build();
    }
}