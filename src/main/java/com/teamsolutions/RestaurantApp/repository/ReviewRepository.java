package com.teamsolutions.RestaurantApp.repository;

import com.teamsolutions.RestaurantApp.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByRestaurantIdAndDeletedFalse(Long restaurantId, Pageable pageable);

    boolean existsByReservationIdAndDeletedFalse(Long reservationId);

    Optional<Review> findByIdAndDeletedFalse(Long id);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.restaurant.id = :restaurantId AND r.deleted = false")
    Double calculateAverageRating(@Param("restaurantId") Long restaurantId);

    long countByRestaurantIdAndDeletedFalse(Long restaurantId);
}
