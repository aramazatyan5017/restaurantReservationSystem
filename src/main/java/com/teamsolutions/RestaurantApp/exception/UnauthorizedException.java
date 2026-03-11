package com.teamsolutions.RestaurantApp.exception;

/**
 * @author aram.azatyan | 3/9/2026 5:01 PM
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
