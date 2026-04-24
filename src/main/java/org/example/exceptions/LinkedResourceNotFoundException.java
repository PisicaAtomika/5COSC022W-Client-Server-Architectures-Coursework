//defines the package location for this custom exception class
package org.example.exceptions;

//creates a new exception class that extends RuntimeException >> no need for a try and catch block
public class LinkedResourceNotFoundException extends RuntimeException {
    //accepts a custom error message as a parameter
    public LinkedResourceNotFoundException(String message) {
        //passes the message up to RuntimeException
        super(message);
    }
}