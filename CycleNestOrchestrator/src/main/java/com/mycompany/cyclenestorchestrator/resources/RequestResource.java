package com.mycompany.cyclenestorchestrator.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mycompany.cyclenestorchestrator.db.ItemDao;
import com.mycompany.cyclenestorchestrator.db.RequestDao;
import com.mycompany.cyclenestorchestrator.db.UserDao;
import com.mycompany.cyclenestorchestrator.model.ErrorResponse;
import com.mycompany.cyclenestorchestrator.model.RentalRequest;
import com.mycompany.cyclenestorchestrator.store.ItemStore;
import com.mycompany.cyclenestorchestrator.store.UserStore;
import java.util.List;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.UUID;

/**
 * REST resource for rental request operations.
 *
 * Endpoints:
 *   POST   /api/requests              - Create a new rental request (status = "pending")
 *   GET    /api/requests              - List all requests
 *   GET    /api/requests/{id}         - Get a single request by ID
 *   PUT    /api/requests/{id}/cancel  - Cancel a request (status -> "cancelled")
 *   DELETE /api/requests/{id}         - Delete a request
 *
 * All request bodies and responses are serialized/deserialized via Jackson
 * using explicit @JsonProperty annotations on the DTO and model classes.
 *
 * @author adeye
 */
@Path("requests")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class RequestResource {

    /**
     * DTO for incoming POST /requests body.
     * Uses @JsonProperty so Jackson deserializes the JSON body into this POJO.
     */
    public static class CreateRequestDTO {
        @JsonProperty("itemId")
        public String itemId;

        @JsonProperty("renterId")
        public String renterId;

        @JsonProperty("daysRequested")
        public int daysRequested;
    }

    /**
     * POST /api/requests
     * Creates a rental request with status "pending".
     * The same item cannot be requested twice (not implemented as full booking;
     * just prevents duplicate pending requests per spec).
     */
    @POST
    public Response createRequest(CreateRequestDTO dto) {
        try {
            if (dto == null || isBlank(dto.itemId) || isBlank(dto.renterId) || dto.daysRequested <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new ErrorResponse("itemId, renterId required and daysRequested must be > 0"))
                        .build();
            }

            ItemStore.getItems();
            UserStore.seedIfEmpty();

            if (ItemDao.findById(dto.itemId) == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new ErrorResponse("Unknown itemId — item not found"))
                        .build();
            }

            if (UserDao.findById(dto.renterId) == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new ErrorResponse("Unknown renterId — user not found"))
                        .build();
            }

            // Check if item already has a pending request — same item cannot be requested twice
            List<RentalRequest> existing = RequestDao.findAll();
            for (RentalRequest req : existing) {
                if (req.getItemId().equals(dto.itemId) && "pending".equals(req.getStatus())) {
                    return Response.status(Response.Status.CONFLICT)
                            .entity(new ErrorResponse("Item already has a pending request — cannot request the same item twice"))
                            .build();
                }
            }

            // Build the RentalRequest POJO — serialized by Jackson on return
            RentalRequest r = new RentalRequest();
            r.setRequestId(UUID.randomUUID().toString());
            r.setItemId(dto.itemId);
            r.setRenterId(dto.renterId);
            r.setDaysRequested(dto.daysRequested);
            r.setStatus("pending");

            RequestDao.insert(r);
            return Response.status(Response.Status.CREATED).entity(r).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity(new ErrorResponse("Internal server error"))
                    .build();
        }
    }

    /** GET /api/requests — returns all requests as a JSON array. */
    @GET
    public Response listRequests() {
        try {
            return Response.ok(RequestDao.findAll()).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity(new ErrorResponse("Internal server error"))
                    .build();
        }
    }

    /** GET /api/requests/{id} — returns a single request or 404. */
    @GET
    @Path("{id}")
    public Response getRequest(@PathParam("id") String id) {
        try {
            RentalRequest r = RequestDao.findById(id);
            if (r == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("Request not found"))
                        .build();
            }
            return Response.ok(r).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity(new ErrorResponse("Internal server error"))
                    .build();
        }
    }

    /**
     * PUT /api/requests/{id}/cancel
     * Updates the request status to "cancelled". Uses PUT because this is
     * a partial update of an existing resource's state (idempotent).
     */
    @PUT
    @Path("{id}/cancel")
    public Response cancelRequest(@PathParam("id") String id) {
        try {
            boolean updated = RequestDao.updateStatus(id, "cancelled");
            if (!updated) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("Request not found"))
                        .build();
            }
            return Response.ok(RequestDao.findById(id)).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity(new ErrorResponse("Internal server error"))
                    .build();
        }
    }

    /** DELETE /api/requests/{id} — permanently removes a request record. */
    @DELETE
    @Path("{id}")
    public Response deleteRequest(@PathParam("id") String id) {
        try {
            boolean deleted = RequestDao.deleteById(id);
            if (!deleted) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("Request not found"))
                        .build();
            }
            return Response.ok(new ErrorResponse("Request deleted successfully")).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity(new ErrorResponse("Internal server error"))
                    .build();
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
