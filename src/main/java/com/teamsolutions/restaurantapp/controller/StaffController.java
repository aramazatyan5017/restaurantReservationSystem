package com.teamsolutions.restaurantapp.controller;

import com.teamsolutions.restaurantapp.controller.base.BaseController;
import com.teamsolutions.restaurantapp.domain.request.RegisterRequest;
import com.teamsolutions.restaurantapp.domain.response.ApiRestResponse;
import com.teamsolutions.restaurantapp.domain.response.AuthResponse;
import com.teamsolutions.restaurantapp.domain.response.UserResponse;
import com.teamsolutions.restaurantapp.security.UserPrincipal;
import com.teamsolutions.restaurantapp.service.StaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * @author aram.azatyan | 3/13/2026 12:08 PM
 */
@RestController
@RequestMapping("/api/restaurants/{restaurantId}/staff")
@Tag(name = "Staff", description = "Restaurant staff management")
public class StaffController extends BaseController {

    @Autowired
    private StaffService staffService;

    @Operation(summary = "Register a new restaurant staff member", description = "Creates a new user account with RESTAURANT_STAFF role")
    @ApiResponse(responseCode = "200", description = "Registration successful")
    @PostMapping("/register")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<AuthResponse>> registerOwner(
            @PathVariable Long restaurantId,
            @Valid @RequestBody RegisterRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse("Registration successful", staffService.register(restaurantId, request, currentUser.getId()));
    }

    @Operation(summary = "List restaurant staff", description = "Get all staff members for a restaurant")
    @GetMapping
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<Page<UserResponse>>> getStaffMembers(
            @PathVariable Long restaurantId,
            @AuthenticationPrincipal UserPrincipal currentUser,
            Pageable pageable) {
        return wrapResponse(staffService.getStaffMembers(restaurantId, currentUser.getId(), pageable));
    }

    @Operation(summary = "Get restaurant staff member", description = "Get details of a specific staff member")
    @GetMapping("/{staffId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<UserResponse>> getStaffDetails(
            @PathVariable Long restaurantId,
            @PathVariable Long staffId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse(staffService.getStaffMember(restaurantId, staffId, currentUser.getId()));
    }
}
