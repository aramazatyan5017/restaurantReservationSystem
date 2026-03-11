package com.teamsolutions.RestaurantApp.repository;

import com.teamsolutions.RestaurantApp.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    List<RestaurantTable> findByRestaurantIdAndActiveTrue(Long restaurantId);

    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId " +
           "AND t.active = true AND t.deleted = false " +
           "AND t.minCapacity <= :partySize AND t.maxCapacity >= :partySize " +
           "AND t.id NOT IN (" +
           "  SELECT r.table.id FROM Reservation r " +
           "  WHERE r.restaurant.id = :restaurantId " +
           "  AND r.reservationDate = :date " +
           "  AND r.status IN ('PENDING', 'CONFIRMED') " +
           "  AND r.startTime < :endTime AND r.endTime > :startTime" +
           ")")
    List<RestaurantTable> findAvailableTables(@Param("restaurantId") Long restaurantId,
                                              @Param("date") LocalDate date,
                                              @Param("startTime") LocalTime startTime,
                                              @Param("endTime") LocalTime endTime,
                                              @Param("partySize") int partySize);
}
