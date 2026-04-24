//defines the package location for this custom exception class
package org.example.exceptions;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

// Error handling
@Provider
//turns a java error into an http response
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable throwable) {
        //prints the error to the console if present to help with fixing the bugs
        throwable.printStackTrace();

        //builds a "500 Internal Server Error" response (part 5.4)
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)

                //transforms it into JSON data for the client to receive
                .type(MediaType.APPLICATION_JSON)

                //creates the message the client will receive
                .entity(Map.of(
                    "error", "An unexpected error occurred",
                    "message", "Please contact the administrator if the problem persists."
                ))

                //builds the response
                .build();
    }
}