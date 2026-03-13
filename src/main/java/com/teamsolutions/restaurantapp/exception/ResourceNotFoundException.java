package com.teamsolutions.restaurantapp.exception;

/**
 * @author aram.azatyan | 3/9/2026 3:53 PM
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
