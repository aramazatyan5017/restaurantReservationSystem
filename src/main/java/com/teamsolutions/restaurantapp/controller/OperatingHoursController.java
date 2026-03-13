package com.teamsolutions.restaurantapp.controller;

import com.teamsolutions.restaurantapp.controller.base.BaseController;
import com.teamsolutions.restaurantapp.domain.request.OperatingHoursRequest;
import com.teamsolutions.restaurantapp.domain.response.ApiRestResponse;
import com.teamsolutions.restaurantapp.domain.response.OperatingHoursResponse;
import com.teamsolutions.restaurantapp.security.UserPrincipal;
import com.teamsolutions.restaurantapp.service.OperatingHoursService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author aram.azatyan | 3/12/2026 11:35 AM
 */
@RestController
@RequestMapping("/api/restaurants/{restaurantId}/operating-hours")
@Tag(name = "Operating Hours", description = "Restaurant operating hours management")
public class OperatingHoursController extends BaseController {

    @Autowired
    private OperatingHoursService operatingHoursService;

    @Operation(summary = "List restaurant operating hours", description = "Get all operating hours for a restaurant")
    @GetMapping
    public ResponseEntity<ApiRestResponse<List<OperatingHoursResponse>>> getOperatingHours(@PathVariable Long restaurantId) {
        return wrapResponse(operatingHoursService.getRestaurantOperatingHours(restaurantId));
    }

    @Operation(summary = "Add operating hours", description = "Add operating hours to the restaurant (owner only)")
    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<List<OperatingHoursResponse>>> createTable(
            @PathVariable Long restaurantId,
            @Valid @RequestBody List<OperatingHoursRequest> request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse("Operating hours created", operatingHoursService
                .createOperatingHours(restaurantId, request, currentUser.getId()));
    }

    @Operation(summary = "Update an operating hours", description = "Update an operating hours details (owner only)")
    @PutMapping("/{operatingHoursId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<OperatingHoursResponse>> updateTable(
            @PathVariable Long restaurantId,
            @PathVariable Long operatingHoursId,
            @Valid @RequestBody OperatingHoursRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse(operatingHoursService
                .updateOperatingHours(restaurantId, operatingHoursId, request, currentUser.getId()));
    }

    @Operation(summary = "Delete an operating hours", description = "Remove an operating hours from the restaurant (owner only)")
    @DeleteMapping("/{operatingHoursId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<Void>> deleteTable(
            @PathVariable Long restaurantId,
            @PathVariable Long operatingHoursId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        operatingHoursService.deleteOperatingHours(restaurantId, operatingHoursId, currentUser.getId());
        return wrapResponse("Operating hours deleted", null);
    }
}
