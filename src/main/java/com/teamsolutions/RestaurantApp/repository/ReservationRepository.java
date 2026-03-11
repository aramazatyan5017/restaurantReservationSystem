package com.teamsolutions.RestaurantApp.repository;

import com.teamsolutions.RestaurantApp.entity.Reservation;
import com.teamsolutions.RestaurantApp.entity.enums.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Page<Reservation> findByCustomerIdAndDeletedFalse(Long customerId, Pageable pageable);

    Page<Reservation> findByRestaurantIdAndDeletedFalse(Long restaurantId, Pageable pageable);

    List<Reservation> findByRestaurantIdAndReservationDateAndDeletedFalse(Long restaurantId, LocalDate date);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.status IN ('PENDING', 'CONFIRMED') " +
           "AND r.startTime < :endTime AND r.endTime > :startTime")
    List<Reservation> findConflictingReservations(@Param("tableId") Long tableId,
                                                  @Param("date") LocalDate date,
                                                  @Param("startTime") LocalTime startTime,
                                                  @Param("endTime") LocalTime endTime);

    long countByRestaurantIdAndStatusAndDeletedFalse(Long restaurantId, ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.reservationDate = :date " +
           "AND r.startTime = :time AND r.status = 'CONFIRMED' AND r.deleted = false")
    List<Reservation> findUpcomingForReminder(@Param("date") LocalDate date,
                                              @Param("time") LocalTime time);

    Optional<Reservation> findByIdAndDeletedFalse(Long id);

    long countByDeletedFalse();
}
