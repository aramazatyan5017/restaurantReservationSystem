package com.teamsolutions.RestaurantApp.controller;

import com.teamsolutions.RestaurantApp.controller.base.BaseController;
import com.teamsolutions.RestaurantApp.domain.request.ReviewRequest;
import com.teamsolutions.RestaurantApp.domain.response.ApiRestResponse;
import com.teamsolutions.RestaurantApp.domain.response.ReviewResponse;
import com.teamsolutions.RestaurantApp.security.UserPrincipal;
import com.teamsolutions.RestaurantApp.service.ReviewService;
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

/**
 * @author aram.azatyan | 3/9/2026 7:01 PM
 */
@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "Restaurant reviews and owner responses")
public class ReviewController extends BaseController {

    @Autowired
    private ReviewService reviewService;

    @Operation(summary = "Get restaurant reviews", description = "List all reviews for a specific restaurant")
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiRestResponse<Page<ReviewResponse>>> getRestaurantReviews(
            @PathVariable Long restaurantId, Pageable pageable) {
        return wrapResponse(reviewService.getRestaurantReviews(restaurantId, pageable));
    }

    @Operation(summary = "Submit a review", description = "Leave a review for a restaurant after a completed reservation (customer only)")
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiRestResponse<ReviewResponse>> createReview(
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse("Review submitted", reviewService.createReview(request, currentUser.getId()));
    }

    @Operation(summary = "Respond to a review", description = "Add an owner response to a customer review (owner only)")
    @PatchMapping("/{id}/respond")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<ReviewResponse>> respondToReview(
            @PathVariable Long id,
            @Parameter(description = "Owner's response text") @RequestParam String response,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse(reviewService.addOwnerResponse(id, response, currentUser.getId()));
    }

    @Operation(summary = "Delete a review", description = "Remove a review from the platform (admin only)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiRestResponse<Void>> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return wrapResponse("Review deleted", null);
    }
}
