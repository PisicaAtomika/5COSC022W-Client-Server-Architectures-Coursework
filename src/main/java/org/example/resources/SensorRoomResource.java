//defines the package location
package org.example.resources;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.exceptions.RoomNotEmptyException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//base URL path for this resource to "/api/v1/rooms"
@Path("/rooms")
public class SensorRoomResource {

    //in-memory database: Key is the Room ID (String), Value is the room details (Map)
    private static final Map<String, Map<String, Object>> rooms = new ConcurrentHashMap<>();

    //method for other classes (like SensorResource) to check if a specific room exists
    public static boolean exists(String roomId) {
        return rooms.containsKey(roomId);
    }

    //handles GET requests to list rooms
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Map<String, Object>> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    //handles POST requests to create a new room
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(Map<String, Object> roomData) {
        String id = (String) roomData.get("id");

        if (id == null || id.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Room ID is required"))
                    .build();
        }

        if (rooms.putIfAbsent(id, roomData) != null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "Room with ID '" + id + "' already exists"))
                    .build();
        }

        return Response.status(Response.Status.CREATED)
                .entity(Map.of("message", "Room created successfully", "room", roomData))
                .build();
    }

    //handles GET requests for a single room by its ID
    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoom(@PathParam("roomId") String roomId) {
        Map<String, Object> room = rooms.get(roomId);

        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Room not found"))
                    .build();
        }

        return Response.ok(room).build();
    }

    //handles DELETE requests to remove a room from the system
    @DELETE
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        if (!rooms.containsKey(roomId)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Room not found"))
                    .build();
        }

        if (SensorResource.hasSensors(roomId)) {
            throw new RoomNotEmptyException("Room '" + roomId + "' has active sensors and cannot be deleted.");
        }

        rooms.remove(roomId);
        return Response.ok(Map.of("message", "Room decommissioned successfully")).build();
    }
}