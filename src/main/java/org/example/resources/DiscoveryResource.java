//defines the package location
package org.example.resources;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.HashMap;
import java.util.Map;

//the base URL path for this class (relative to the @ApplicationPath "/api/v1") (part 1.1)
@Path("/")
public class DiscoveryResource {

    //method to handle HTTP GET requests
    @GET
    //convert the returned Map into a JSON object for the user
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> getDiscovery() {
        //main container (Map) to hold all the API information
        Map<String, Object> metadata = new HashMap<>();

        //simple text info about the API version and its release status
        metadata.put("version", "1.0.0");
        metadata.put("status", "GA");

        //second container specifically for contact info
        Map<String, String> contact = new HashMap<>();
        contact.put("admin", "Admin Name");
        contact.put("email", "admin@example.com");
        //contact container inside the main metadata container
        metadata.put("contact", contact);

        //third container to act as a "Map" for the API's features
        Map<String, String> links = new HashMap<>();
        links.put("rooms", "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        links.put("users", "/api/v1/users");
        //links container inside the main metadata container
        metadata.put("resources", links);

        //returns the main container
        return metadata;
    }
}