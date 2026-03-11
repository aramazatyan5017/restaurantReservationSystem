package com.teamsolutions.RestaurantApp.domain.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * @author aram.azatyan | 3/9/2026 5:05 PM
 */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password) {
}
