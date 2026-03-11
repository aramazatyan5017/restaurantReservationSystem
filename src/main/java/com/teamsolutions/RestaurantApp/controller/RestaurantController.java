package com.teamsolutions.RestaurantApp.controller;

import com.teamsolutions.RestaurantApp.controller.base.BaseController;
import com.teamsolutions.RestaurantApp.domain.request.RestaurantRequest;
import com.teamsolutions.RestaurantApp.domain.response.ApiRestResponse;
import com.teamsolutions.RestaurantApp.domain.response.RestaurantResponse;
import com.teamsolutions.RestaurantApp.security.UserPrincipal;
import com.teamsolutions.RestaurantApp.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author aram.azatyan | 3/9/2026 7:01 PM
 */
@RestController
@RequestMapping("/api/restaurants")
@Tag(name = "Restaurants", description = "Restaurant discovery, management, and approval")
public class RestaurantController extends BaseController {

    @Autowired
    private RestaurantService restaurantService;

    @Operation(summary = "Search restaurants", description = "Search and filter approved restaurants by name, cuisine type, and price range")
    @GetMapping
    public ResponseEntity<ApiRestResponse<Page<RestaurantResponse>>> searchRestaurants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String cuisineType,
            @RequestParam(required = false) Integer priceRange,
            Pageable pageable) {
        return wrapResponse(restaurantService.searchRestaurants(name, cuisineType, priceRange, pageable));
    }

    @Operation(summary = "Get restaurant details", description = "Retrieve a single restaurant by its ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiRestResponse<RestaurantResponse>> getRestaurant(@PathVariable Long id) {
        return wrapResponse(restaurantService.getRestaurant(id));
    }

    @Operation(summary = "Create a restaurant", description = "Register a new restaurant (requires RESTAURANT_OWNER role)")
    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<RestaurantResponse>> createRestaurant(
            @Valid @RequestBody RestaurantRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse("Restaurant created",
                restaurantService.createRestaurant(request, currentUser.getId()));
    }

    @Operation(summary = "Update a restaurant", description = "Update restaurant details (owner only)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<RestaurantResponse>> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse(restaurantService.updateRestaurant(id, request, currentUser.getId()));
    }

    @Operation(summary = "Delete a restaurant", description = "Delete a restaurant (owner only)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<Void>> deleteRestaurant(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        restaurantService.deleteRestaurant(id, currentUser.getId());
        return wrapResponse("Restaurant deleted", null);
    }

    @Operation(summary = "Get my restaurants", description = "List all restaurants owned by the current user")
    @GetMapping("/my")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<List<RestaurantResponse>>> getMyRestaurants(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse(restaurantService.getOwnerRestaurants(currentUser.getId()));
    }

    @Operation(summary = "Get pending restaurants", description = "List restaurants awaiting approval (admin only)")
    @GetMapping("/pending")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiRestResponse<Page<RestaurantResponse>>> getPendingRestaurants(Pageable pageable) {
        return wrapResponse(restaurantService.getPendingRestaurants(pageable));
    }

    @Operation(summary = "Approve or reject a restaurant", description = "Approve or reject a pending restaurant (admin only)")
    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiRestResponse<RestaurantResponse>> approveRestaurant(
            @PathVariable Long id,
            @Parameter(description = "true to approve, false to reject") @RequestParam boolean approved) {
        return wrapResponse(restaurantService.approveRestaurant(id, approved));
    }
}
