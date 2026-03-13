package com.teamsolutions.restaurantapp.controller;

import com.teamsolutions.restaurantapp.controller.base.BaseController;
import com.teamsolutions.restaurantapp.domain.request.LoginRequest;
import com.teamsolutions.restaurantapp.domain.request.RegisterRequest;
import com.teamsolutions.restaurantapp.domain.response.ApiRestResponse;
import com.teamsolutions.restaurantapp.domain.response.AuthResponse;
import com.teamsolutions.restaurantapp.entity.enums.Role;
import com.teamsolutions.restaurantapp.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author aram.azatyan | 3/9/2026 4:47 PM
 */
@RestController
@RequestMapping("/api/auth")
@Tag( name = "Authentication", description = "User registration, login and password management")
public class AuthController extends BaseController {

    @Autowired
    private AuthService authService;

    @Operation(summary = "Register a new customer", description = "Creates a new user account with CUSTOMER role")
    @ApiResponse(responseCode = "200", description = "Registration successful")
    @PostMapping("/register")
    public ResponseEntity<ApiRestResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return wrapResponse("Registration successful", authService.register(request, Role.CUSTOMER));
    }

    @Operation(summary = "Register a new restaurant owner", description = "Creates a new user account with RESTAURANT_OWNER role")
    @ApiResponse(responseCode = "200", description = "Registration successful")
    @PostMapping("/register/owner")
    public ResponseEntity<ApiRestResponse<AuthResponse>> registerOwner(@Valid @RequestBody RegisterRequest request) {
        return wrapResponse("Registration successful", authService.register(request, Role.RESTAURANT_OWNER));
    }

    @Operation(summary = "Authenticate user", description = "Login with email and password, returns JWT token")
    @ApiResponse(responseCode = "200", description = "Login successful")
    @PostMapping("/login")
    public ResponseEntity<ApiRestResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return wrapResponse(authService.login(request));
    }

    @Operation(summary = "Request password reset", description = "Sends a password reset link to the provided email if it exists")
    @PostMapping("/password-reset/request")
    public ResponseEntity<ApiRestResponse<Void>> requestPasswordReset(
            @Parameter(description = "User's email address") @RequestParam String email) {
        authService.requestPasswordReset(email);
        return wrapResponse("If the email exists, a reset link has been sent", null);
    }

    @Operation(summary = "Confirm password reset", description = "Resets the password using the token received via email")
    @PostMapping("/password-reset/confirm")
    public ResponseEntity<ApiRestResponse<Void>> resetPassword(
            @Parameter(description = "Password reset token") @RequestParam String token,
            @Parameter(description = "New password") @RequestParam String newPassword) {
        authService.resetPassword(token, newPassword);
        return wrapResponse("Password has been reset", null);
    }
}
