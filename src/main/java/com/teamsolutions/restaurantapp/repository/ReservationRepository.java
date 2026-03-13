package com.teamsolutions.restaurantapp.repository;

import com.teamsolutions.restaurantapp.entity.Reservation;
import com.teamsolutions.restaurantapp.entity.enums.ReservationStatus;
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

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Page<Reservation> findByCustomerId(Long customerId, Pageable pageable);

    Page<Reservation> findByRestaurantId(Long restaurantId, Pageable pageable);

    List<Reservation> findByRestaurantIdAndReservationDate(Long restaurantId, LocalDate date);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.status IN ('PENDING', 'CONFIRMED') " +
           "AND r.startTime < :endTime AND r.endTime > :startTime")
    List<Reservation> findConflictingReservations(@Param("tableId") Long tableId,
                                                  @Param("date") LocalDate date,
                                                  @Param("startTime") LocalTime startTime,
                                                  @Param("endTime") LocalTime endTime);

    long countByRestaurantIdAndStatus(Long restaurantId, ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.reservationDate = :date " +
           "AND r.startTime = :time AND r.status = 'CONFIRMED' AND r.deleted = false")
    List<Reservation> findUpcomingForReminder(@Param("date") LocalDate date,
                                              @Param("time") LocalTime time);

    long countBy();
}
