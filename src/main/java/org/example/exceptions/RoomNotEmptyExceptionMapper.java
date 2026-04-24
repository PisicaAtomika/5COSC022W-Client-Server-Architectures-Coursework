//defines the package location for this custom exception class
package org.example.exceptions;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

//marks this class so the server automatically finds and uses it if needed
@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> {
    //overrides the method that tells the server how to react when this specific error occurs
    @Override
    //starts building a response with HTTP 409 Conflict status (part 5.1)
    public Response toResponse(RoomNotEmptyException exception) {
        return Response.status(Response.Status.CONFLICT)
                //error message is in JSON format
                .type(MediaType.APPLICATION_JSON)

                //creates the JSON body containing the error and message from the 409 error code
                .entity(Map.of("error", "Room is currently occupied by active hardware", "details", exception.getMessage()))

                // builds the response
                .build();
    }
}