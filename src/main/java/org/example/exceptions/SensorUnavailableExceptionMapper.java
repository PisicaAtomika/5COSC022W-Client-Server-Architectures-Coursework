//defines the package location for this custom exception class
package org.example.exceptions;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

//marks this class so the server automatically finds and uses it if needed
@Provider
public class SensorUnavailableExceptionMapper implements ExceptionMapper<SensorUnavailableException> {
    //overrides the method that tells the server how to react when this specific error occurs
    @Override
    //starts building a response with HTTP 403 Forbidden status (part 5.3)
    public Response toResponse(SensorUnavailableException exception) {
        return Response.status(Response.Status.FORBIDDEN)
                //error message is in JSON format
                .type(MediaType.APPLICATION_JSON)

                //creates the JSON body containing the error and message from the 403 error code
                .entity(Map.of(
                    "error", "Sensor Unavailable",
                    "details", exception.getMessage()
                ))

                //builds the response
                .build();
    }
}