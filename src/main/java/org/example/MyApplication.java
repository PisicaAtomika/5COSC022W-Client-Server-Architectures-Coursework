package org.example;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.example.exceptions.*;
import org.example.resources.*;
import org.glassfish.jersey.jsonb.JsonBindingFeature;
import java.util.HashSet;
import java.util.Set;

@ApplicationPath("/api/v1")
public class MyApplication extends Application {
    public MyApplication() {}

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        
        // Resources
        classes.add(DiscoveryResource.class);
        classes.add(SensorRoomResource.class);
        classes.add(SensorResource.class);
        
        // Exception Mappers
        classes.add(RoomNotEmptyExceptionMapper.class);
        classes.add(LinkedResourceNotFoundExceptionMapper.class);
        classes.add(SensorUnavailableExceptionMapper.class);
        classes.add(GlobalExceptionMapper.class);
        
        // Filters
        classes.add(LoggingFilter.class);
        
        // JSON Feature
        classes.add(JsonBindingFeature.class);
        
        return classes;
    }
}