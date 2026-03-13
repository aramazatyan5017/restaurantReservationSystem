package com.teamsolutions.restaurantapp.service;

import com.teamsolutions.restaurantapp.domain.request.ReviewRequest;
import com.teamsolutions.restaurantapp.domain.response.ReviewResponse;
import com.teamsolutions.restaurantapp.entity.Reservation;
import com.teamsolutions.restaurantapp.entity.Restaurant;
import com.teamsolutions.restaurantapp.entity.Review;
import com.teamsolutions.restaurantapp.entity.User;
import com.teamsolutions.restaurantapp.entity.enums.ReservationStatus;
import com.teamsolutions.restaurantapp.exception.BadRequestException;
import com.teamsolutions.restaurantapp.exception.ResourceNotFoundException;
import com.teamsolutions.restaurantapp.repository.ReservationRepository;
import com.teamsolutions.restaurantapp.repository.RestaurantRepository;
import com.teamsolutions.restaurantapp.repository.ReviewRepository;
import com.teamsolutions.restaurantapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author aram.azatyan | 3/9/2026 7:03 PM
 */
@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public ReviewResponse createReview(ReviewRequest request, Long customerId) {
        Reservation reservation = reservationRepository.findById(request.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new BadRequestException("You can only review your own reservations");
        }

        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new BadRequestException("Can only review completed reservations");
        }

        if (reviewRepository.existsByReservationId(reservation.getId())) {
            throw new BadRequestException("You have already reviewed this reservation");
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Review review = Review.builder()
                .customer(customer)
                .restaurant(reservation.getRestaurant())
                .reservation(reservation)
                .rating(request.rating())
                .comment(request.comment())
                .build();

        review = reviewRepository.save(review);

        restaurantRepository.updateRestaurantRatingNew(reservation.getRestaurant().getId(), request.rating());

//        updateRestaurantRating(reservation.getRestaurant().getId());

        return mapToResponse(review);
    }

    @Transactional
    public ReviewResponse addOwnerResponse(Long reviewId, String response, Long ownerId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        if (!review.getRestaurant().getOwner().getId().equals(ownerId)) {
            throw new BadRequestException("You can only respond to reviews of your own restaurant");
        }

        review.setOwnerResponse(response);
        review = reviewRepository.save(review);
        return mapToResponse(review);
    }

    public Page<ReviewResponse> getRestaurantReviews(Long restaurantId, Pageable pageable) {
        return reviewRepository.findByRestaurantId(restaurantId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        reviewRepository.delete(review);

//        Review review = reviewRepository.findByIdAndDeletedFalse(reviewId)
//                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
//        review.setDeleted(true);
//
//        reviewRepository.save(review);

        restaurantRepository.updateRestaurantRatingDelete(review.getRestaurant().getId(), review.getRating());

//        updateRestaurantRating(review.getRestaurant().getId());
    }

    private void updateRestaurantRating(Long restaurantId) {
        Double avg = reviewRepository.calculateAverageRating(restaurantId);
        long count = reviewRepository.countByRestaurantId(restaurantId);

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        restaurant.setAverageRating(avg != null ? avg : 0.0);
        restaurant.setReviewCount((int) count);
        restaurantRepository.save(restaurant);
    }

    private ReviewResponse mapToResponse(Review r) {
        return new ReviewResponse(
                r.getId(),
                r.getCustomer().getName(),
                r.getRating(),
                r.getComment(),
                r.getOwnerResponse(),
                r.getCreatedAt()
        );
    }
}
