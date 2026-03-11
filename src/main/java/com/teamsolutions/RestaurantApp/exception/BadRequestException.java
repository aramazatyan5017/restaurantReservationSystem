package com.teamsolutions.RestaurantApp.exception;

/**
 * @author aram.azatyan | 3/9/2026 5:01 PM
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
