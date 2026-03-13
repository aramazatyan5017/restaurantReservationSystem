package com.teamsolutions.restaurantapp.repository;

import com.teamsolutions.restaurantapp.entity.Restaurant;
import com.teamsolutions.restaurantapp.entity.enums.RestaurantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    Page<Restaurant> findByStatus(RestaurantStatus status, Pageable pageable);

    @Query("""
       SELECT r FROM Restaurant r WHERE r.status = 'APPROVED'
       AND (:name IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%')))
       AND (:cuisineType IS NULL OR LOWER(r.cuisineType) = LOWER(:cuisineType))
       AND (:priceRange IS NULL OR r.priceRange = :priceRange)
       """)
    Page<Restaurant> searchRestaurants(@Param("name") String name,
                                       @Param("cuisineType") String cuisineType,
                                       @Param("priceRange") Integer priceRange,
                                       Pageable pageable);

    @Query("""
        SELECT r FROM Restaurant r
        LEFT JOIN FETCH r.reservationRule
        LEFT JOIN FETCH r.operatingHours
        LEFT JOIN FETCH r.tables
        WHERE r.owner.id = :ownerId
        ORDER BY r.id ASC
        """)
//    @EntityGraph(attributePaths = {"reservationRule", "operatingHours", "tables"})
    List<Restaurant> findByOwnerId(Long ownerId);

    @Modifying
    @Query("""
        UPDATE Restaurant r SET
        r.averageRating = CASE
            WHEN r.reviewCount = 0 THEN :newRating
            ELSE ROUND(
                CAST(
                    ((r.averageRating * r.reviewCount) + :newRating) / (r.reviewCount + 1)
                AS double), 2)
        END,
        r.reviewCount = r.reviewCount + 1
        WHERE r.id = :id
        """)
    void updateRestaurantRatingNew(@Param("id") Long id,
                                   @Param("newRating") double newRating);

    @Modifying
    @Query("""
        UPDATE Restaurant r SET
        r.averageRating = CASE
            WHEN r.reviewCount <= 1 THEN 0.0
            ELSE ROUND(
                CAST(
                    ((r.averageRating * r.reviewCount) - :deleteRating) / (r.reviewCount - 1)
                AS double), 2)
        END,
        r.reviewCount = r.reviewCount - 1
        WHERE r.id = :id
        """)
    void updateRestaurantRatingDelete(@Param("id") Long id,
                                      @Param("deleteRating") double deleteRating);
    
    long countByStatus(RestaurantStatus status);
}