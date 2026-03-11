package com.teamsolutions.RestaurantApp.controller;

import com.teamsolutions.RestaurantApp.controller.base.BaseController;
import com.teamsolutions.RestaurantApp.domain.request.ReservationRequest;
import com.teamsolutions.RestaurantApp.domain.response.ApiRestResponse;
import com.teamsolutions.RestaurantApp.domain.response.AvailabilityResponse;
import com.teamsolutions.RestaurantApp.domain.response.ReservationResponse;
import com.teamsolutions.RestaurantApp.entity.enums.ReservationStatus;
import com.teamsolutions.RestaurantApp.security.UserPrincipal;
import com.teamsolutions.RestaurantApp.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * @author aram.azatyan | 3/9/2026 6:25 PM
 */
@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "Table reservation booking, cancellation, and management")
public class ReservationController extends BaseController {

    @Autowired
    private ReservationService reservationService;

    @Operation(summary = "Check table availability", description = "Get available time slots for a restaurant on a given date and party size")
    @GetMapping("/availability")
    public ResponseEntity<ApiRestResponse<AvailabilityResponse>> getAvailability(
            @Parameter(description = "Restaurant ID") @RequestParam Long restaurantId,
            @Parameter(description = "Date to check (yyyy-MM-dd)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Number of guests") @RequestParam int partySize) {
        return wrapResponse(reservationService.getAvailability(restaurantId, date, partySize));
    }

    @Operation(summary = "Create a reservation", description = "Book a table at a restaurant (requires CUSTOMER role)")
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiRestResponse<ReservationResponse>> createReservation(
            @Valid @RequestBody ReservationRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse(reservationService.createReservation(request, currentUser.getId()));
    }

    @Operation(summary = "Cancel a reservation", description = "Cancel an existing reservation (subject to cancellation window rules)")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiRestResponse<ReservationResponse>> cancelReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse(reservationService.cancelReservation(id, currentUser.getId()));
    }

    @Operation(summary = "Update reservation status", description = "Update status (e.g., CONFIRMED, SEATED, COMPLETED, NO_SHOW) — owner/staff only")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'RESTAURANT_STAFF')")
    public ResponseEntity<ApiRestResponse<ReservationResponse>> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "New reservation status") @RequestParam ReservationStatus status) {
        return wrapResponse(reservationService.updateReservationStatus(id, status));
    }

    @Operation(summary = "Get my reservations", description = "List all reservations for the current customer")
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiRestResponse<Page<ReservationResponse>>> getMyReservations(
            @AuthenticationPrincipal UserPrincipal currentUser,
            Pageable pageable) {
        return wrapResponse(reservationService.getCustomerReservations(currentUser.getId(), pageable));
    }

    @Operation(summary = "Get restaurant reservations", description = "List all reservations for a specific restaurant (owner/staff only)")
    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'RESTAURANT_STAFF')")
    public ResponseEntity<ApiRestResponse<Page<ReservationResponse>>> getRestaurantReservations(
            @PathVariable Long restaurantId,
            Pageable pageable) {
        return wrapResponse(reservationService.getRestaurantReservations(restaurantId, pageable));
    }
}
