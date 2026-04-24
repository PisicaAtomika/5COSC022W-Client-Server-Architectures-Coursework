//defines the package where this error handler lives
package org.example.exceptions;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

//marks this class so the server automatically finds and uses it if needed
@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
    //overrides the method that tells the server how to react when this specific error occurs
    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        //building a response with the HTTP status 422 (Unprocessable Entity) (part 5.2)
        return Response.status(422)
                //error message is in JSON format
                .type(MediaType.APPLICATION_JSON)

                //creates the JSON body containing the error and message from the 422 error code
                .entity(Map.of(
                    "error", "Dependency Validation Failed",
                    "details", exception.getMessage()
                ))
                //builds the response
                .build();
    }
}