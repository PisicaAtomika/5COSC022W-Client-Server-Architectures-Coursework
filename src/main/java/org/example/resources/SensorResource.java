package org.example.resources;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.exceptions.LinkedResourceNotFoundException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Path("/sensors")
public class SensorResource {

    private static final Map<String, Map<String, Object>> sensors = new ConcurrentHashMap<>();

    public static void updateSensorValue(String sensorId, Object newValue) {
        Map<String, Object> sensor = sensors.get(sensorId);
        if (sensor != null) {
            sensor.put("currentValue", newValue);
        }
    }

    public static boolean hasSensors(String roomId) {
        return sensors.values().stream().anyMatch(s -> roomId.equals(s.get("roomId")));
    }

    public static String getSensorStatus(String sensorId) {
        Map<String, Object> sensor = sensors.get(sensorId);
        return sensor != null ? (String) sensor.get("status") : null;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Map<String, Object>> getAllSensors(
            @QueryParam("roomId") String roomId,
            @QueryParam("type") String type) {
        
        return sensors.values().stream()
                .filter(sensor -> (roomId == null || roomId.isEmpty() || roomId.equals(sensor.get("roomId"))))
                .filter(sensor -> (type == null || type.isEmpty() || type.equals(sensor.get("type"))))
                .collect(Collectors.toList());
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createSensor(Map<String, Object> sensorData) {
        String id = (String) sensorData.get("id");
        String roomId = (String) sensorData.get("roomId");

        if (id == null || id.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Sensor ID is required"))
                    .build();
        }

        if (roomId == null || roomId.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Room ID is required"))
                    .build();
        }

        if (!SensorRoomResource.exists(roomId)) {
            throw new LinkedResourceNotFoundException("Room with ID '" + roomId + "' does not exist");
        }

        if (sensors.putIfAbsent(id, sensorData) != null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "Sensor with ID '" + id + "' already exists"))
                    .build();
        }

        return Response.status(Response.Status.CREATED)
                .entity(Map.of("message", "Sensor created successfully", "sensor", sensorData))
                .build();
    }

    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Map<String, Object> sensor = sensors.get(sensorId);

        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Sensor not found"))
                    .build();
        }

        return Response.ok(sensor).build();
    }

    @DELETE
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteSensor(@PathParam("sensorId") String sensorId) {
        Map<String, Object> removedSensor = sensors.remove(sensorId);

        if (removedSensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Sensor not found"))
                    .build();
        }

        return Response.ok(Map.of("message", "Sensor removed successfully")).build();
    }

    @Path("/{sensorId}/read")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        if (!sensors.containsKey(sensorId)) {
            throw new WebApplicationException(Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Sensor not found"))
                    .build());
        }
        return new SensorReadingResource(sensorId);
    }
}