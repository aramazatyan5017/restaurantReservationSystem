package com.teamsolutions.restaurantapp.domain.response;

/**
 * @author aram.azatyan | 3/9/2026 5:14 PM
 */
public record UserResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String role,
        String preferredLanguage) {
}
