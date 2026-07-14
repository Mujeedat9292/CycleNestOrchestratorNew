package com.mycompany.cyclenestorchestrator.resources;

import com.mycompany.cyclenestorchestrator.db.UserDao;
import com.mycompany.cyclenestorchestrator.model.ErrorResponse;
import com.mycompany.cyclenestorchestrator.model.User;
import com.mycompany.cyclenestorchestrator.store.UserStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * REST resource for user lookups.
 * Responses use User POJO serialized by Jackson via @JsonProperty annotations.
 *
 * @author adeye
 */
@Path("users")
@Produces(MediaType.APPLICATION_JSON)
public class UserResource {

    /** GET /api/users — list all users. */
    @GET
    public Response listUsers() {
        try {
            UserStore.seedIfEmpty();
            return Response.ok(UserDao.findAll()).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity(new ErrorResponse("Internal server error"))
                    .build();
        }
    }

    /** GET /api/users/{id} — get a single user or 404. */
    @GET
    @Path("{id}")
    public Response getUser(@PathParam("id") String id) {
        try {
            UserStore.seedIfEmpty();
            User u = UserDao.findById(id);
            if (u == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("User not found"))
                        .build();
            }
            return Response.ok(u).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity(new ErrorResponse("Internal server error"))
                    .build();
        }
    }
}
