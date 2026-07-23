package com.mycompany.cyclenestorchestrator.security;

import com.mycompany.cyclenestorchestrator.model.ErrorResponse;
import com.mycompany.cyclenestorchestrator.services.OsrmClient;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Global exception mapper that converts uncaught exceptions into structured
 * JSON error responses using the ErrorResponse POJO (serialized by Jackson).
 *
 * This prevents stack traces leaking to clients (security best practice)
 * and ensures a consistent error format across all endpoints.
 *
 * @author adeye
 */
@Provider
public class ApiExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable ex) {

        // Client input errors — 400
        if (ex instanceof IllegalArgumentException) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(ex.getMessage()))
                    .build();
        }

        // OSRM errors carry their own HTTP status (503, 502)
        if (ex instanceof OsrmClient.OsrmException) {
            OsrmClient.OsrmException oe = (OsrmClient.OsrmException) ex;
            return Response.status(oe.getStatus())
                    .entity(new ErrorResponse(oe.getMessage()))
                    .build();
        }

        // All other server-side errors — log internally, never expose to client
        ex.printStackTrace();
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Internal server error"))
                .build();
    }
}
