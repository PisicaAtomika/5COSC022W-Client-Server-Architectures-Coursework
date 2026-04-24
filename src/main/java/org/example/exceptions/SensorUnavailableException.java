//defines the package location for this custom exception class
package org.example.exceptions;

//creates a custom error class that extends RuntimeException >> no need for a try and catch block
public class SensorUnavailableException extends RuntimeException {
    //constructor that takes a specific error message
    public SensorUnavailableException(String message) {
        //passes the message up to RuntimeException
        super(message);
    }
}