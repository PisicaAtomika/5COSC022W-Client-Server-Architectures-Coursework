//defines the package location
package org.example.resources;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.exceptions.SensorUnavailableException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class SensorReadingResource {
    //the ID of the specific sensor that this is currently managing
    private final String sensorId;

    //memory storage that maps a Sensor ID to a List of its measurement history
    private static final Map<String, List<Map<String, Object>>> readingsLog = new ConcurrentHashMap<>();

    //constructor that confirms the sensor ID when this resource is created
    public SensorReadingResource(String sensorId) {

        this.sensorId = sensorId;
    }

    //handles GET requests (check readings)
    @GET
    //list is sent back to the user as a JSON array
    @Produces(MediaType.APPLICATION_JSON)
    //looks up the log for this sensor/returns an empty list if no readings have been made
    public List<Map<String, Object>> getReadings() {

        return readingsLog.getOrDefault(sensorId, new ArrayList<>());
    }

    //handles POST requests (create readings)
    @POST
    //send data in JSON format
    @Consumes(MediaType.APPLICATION_JSON)
    //JSON confirmation message
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(Map<String, Object> readingData) {

        //current status of this specific sensor
        String status = SensorResource.getSensorStatus(sensorId);
        //sensor is being repaired, it cannot record new data 403 Forbidden
        if ("MAINTENANCE".equalsIgnoreCase(status)) {
            //custom exception which is then caught by a Mapper to return a clean error
            throw new SensorUnavailableException("Sensor '" + sensorId + "' is currently in MAINTENANCE mode and cannot accept readings.");
        }
        //thread-safe way to: 1. Create a log for the sensor if missing, 2. Add the new reading to the list
        readingsLog.computeIfAbsent(sensorId, k -> new CopyOnWriteArrayList<>()).add(readingData);
        
        //extracts the actual measurement value from the submitted JSON
        Object value = readingData.get("value");
        if (value != null) {
            //updates the "Current Value" on the main sensor so it reflects the latest data
            SensorResource.updateSensorValue(sensorId, value);
        }

        //HTTP 201 Created status and a success message to the sensor/client
        return Response.status(Response.Status.CREATED)
                .entity(Map.of("message", "Reading added successfully", "sensorId", sensorId))
                .build();
    }
}