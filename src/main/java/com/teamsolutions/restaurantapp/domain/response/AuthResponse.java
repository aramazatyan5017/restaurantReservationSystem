package com.teamsolutions.restaurantapp.domain.response;

/**
 * @author aram.azatyan | 3/9/2026 5:09 PM
 */
public record AuthResponse(
        String token,
        String type,
        UserResponse user) {

        public AuthResponse {
            if (type == null) {
                type = "Bearer";
            }
        }

        public AuthResponse(String token, UserResponse user) {
            this(token, "Bearer", user);
        }
}
