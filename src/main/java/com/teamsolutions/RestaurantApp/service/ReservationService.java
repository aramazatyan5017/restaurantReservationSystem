package com.teamsolutions.RestaurantApp.service;

import com.teamsolutions.RestaurantApp.domain.request.ReservationRequest;
import com.teamsolutions.RestaurantApp.domain.response.AvailabilityResponse;
import com.teamsolutions.RestaurantApp.domain.response.ReservationResponse;
import com.teamsolutions.RestaurantApp.entity.*;
import com.teamsolutions.RestaurantApp.entity.enums.ReservationStatus;
import com.teamsolutions.RestaurantApp.entity.enums.RestaurantStatus;
import com.teamsolutions.RestaurantApp.exception.BadRequestException;
import com.teamsolutions.RestaurantApp.exception.ResourceNotFoundException;
import com.teamsolutions.RestaurantApp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author aram.azatyan | 3/9/2026 6:27 PM
 */
@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private ReservationRuleRepository ruleRepository;

    @Autowired
    private OperatingHoursRepository hoursRepository;

    @Autowired
    private BlockedDateRepository blockedDateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date, int partySize) {
        Restaurant restaurant = restaurantRepository.findByIdAndDeletedFalse(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (restaurant.getStatus() != RestaurantStatus.APPROVED) {
            throw new BadRequestException("Restaurant is not available for booking");
        }

        if (blockedDateRepository.existsByRestaurantIdAndBlockedDate(restaurantId, date)) {
            return new AvailabilityResponse(new ArrayList<>());
        }

        DayOfWeek dayOfWeek = date.getDayOfWeek();
        OperatingHours hours = hoursRepository.findByRestaurantIdAndDayOfWeek(restaurantId, dayOfWeek)
                .orElseThrow(() -> new BadRequestException("No operating hours set for " + dayOfWeek));

        if (hours.isClosed()) {
            return new AvailabilityResponse(new ArrayList<>());
        }

        ReservationRule rule = ruleRepository.findByRestaurantId(restaurantId)
                .orElse(ReservationRule.builder().build());

        List<AvailabilityResponse.TimeSlot> slots = new ArrayList<>();
        LocalTime slotStart = hours.getOpenTime();
        int slotMinutes = rule.getSlotDurationMinutes();
        int bufferMinutes = rule.getBufferMinutes();

        while (!slotStart.plusMinutes(slotMinutes).isAfter(hours.getCloseTime())) {
            LocalTime slotEnd = slotStart.plusMinutes(slotMinutes);

            List<RestaurantTable> available = tableRepository.findAvailableTables(
                    restaurantId, date, slotStart, slotEnd, partySize);

            if (!available.isEmpty()) {
                slots.add(new AvailabilityResponse.TimeSlot(slotStart, slotEnd, available.size()));
            }

            slotStart = slotStart.plusMinutes(slotMinutes + bufferMinutes);
        }

        return new AvailabilityResponse(slots);
    }

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, Long customerId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Restaurant restaurant = restaurantRepository.findByIdAndDeletedFalse(request.restaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (restaurant.getStatus() != RestaurantStatus.APPROVED) {
            throw new BadRequestException("Restaurant is not available for booking");
        }

        // Check no-show threshold
        if (restaurant.getNoShowThreshold() != null
                && customer.getNoShowCount() >= restaurant.getNoShowThreshold()) {
            throw new BadRequestException("You have been blocked from booking at this restaurant due to repeated no-shows");
        }

        ReservationRule rule = ruleRepository.findByRestaurantId(restaurant.getId())
                .orElse(ReservationRule.builder().build());

        // Validate advance booking
        if (request.date().isAfter(LocalDate.now().plusDays(rule.getMaxAdvanceDays()))) {
            throw new BadRequestException("Cannot book more than " + rule.getMaxAdvanceDays() + " days in advance");
        }

        if (blockedDateRepository.existsByRestaurantIdAndBlockedDate(restaurant.getId(), request.date())) {
            throw new BadRequestException("Restaurant is closed on this date");
        }

        LocalTime endTime = request.time().plusMinutes(rule.getSlotDurationMinutes());

        // Find an available table with a pessimistic lock
        List<RestaurantTable> availableTables = tableRepository.findAvailableTables(
                restaurant.getId(), request.date(), request.time(), endTime, request.partySize());

        if (availableTables.isEmpty()) {
            throw new BadRequestException("No tables available for the selected time and party size");
        }

        RestaurantTable assignedTable = availableTables.getFirst();

        // Double-check with pessimistic lock
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                assignedTable.getId(), request.date(), request.time(), endTime);

        if (!conflicts.isEmpty()) {
            throw new BadRequestException("Selected time slot is no longer available");
        }

        ReservationStatus initialStatus = restaurant.isManualApproval()
                ? ReservationStatus.PENDING
                : ReservationStatus.CONFIRMED;

        Reservation reservation = Reservation.builder()
                .customer(customer)
                .restaurant(restaurant)
                .table(assignedTable)
                .reservationDate(request.date())
                .startTime(request.time())
                .endTime(endTime)
                .partySize(request.partySize())
                .status(initialStatus)
                .specialRequests(request.specialRequests())
                .build();

        reservation = reservationRepository.save(reservation);

        emailService.sendBookingConfirmation(
                customer.getEmail(),
                restaurant.getName(),
                reservation.getReservationDate(),
                reservation.getStartTime(),
                reservation.getPartySize(),
                customer.getPreferredLanguage());

        return mapToResponse(reservation);
    }

    @Transactional
    public ReservationResponse cancelReservation(Long reservationId, Long userId) {
        Reservation reservation = reservationRepository.findByIdAndDeletedFalse(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        boolean isCustomer = reservation.getCustomer().getId().equals(userId);
        boolean isStaff = reservation.getRestaurant().getOwner().getId().equals(userId);

        if (!isCustomer && !isStaff) {
            throw new BadRequestException("Not authorized to cancel this reservation");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED
                || reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BadRequestException("Reservation cannot be cancelled in its current state");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation = reservationRepository.save(reservation);

        emailService.sendCancellationConfirmation(
                reservation.getCustomer().getEmail(),
                reservation.getRestaurant().getName(),
                reservation.getReservationDate(),
                reservation.getStartTime(),
                reservation.getCustomer().getPreferredLanguage());

        return mapToResponse(reservation);
    }

    @Transactional
    public ReservationResponse updateReservationStatus(Long reservationId, ReservationStatus status) {
        Reservation reservation = reservationRepository.findByIdAndDeletedFalse(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        reservation.setStatus(status);

        if (status == ReservationStatus.NO_SHOW) {
            User customer = reservation.getCustomer();
            customer.setNoShowCount(customer.getNoShowCount() + 1);
            userRepository.save(customer);
        }

        reservation = reservationRepository.save(reservation);
        return mapToResponse(reservation);
    }

    public Page<ReservationResponse> getCustomerReservations(Long customerId, Pageable pageable) {
        return reservationRepository.findByCustomerIdAndDeletedFalse(customerId, pageable)
                .map(this::mapToResponse);
    }

    public Page<ReservationResponse> getRestaurantReservations(Long restaurantId, Pageable pageable) {
        return reservationRepository.findByRestaurantIdAndDeletedFalse(restaurantId, pageable)
                .map(this::mapToResponse);
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getRestaurant().getName(),
                reservation.getRestaurant().getId(),
                reservation.getTable().getTableNumber(),
                reservation.getReservationDate(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getPartySize(),
                reservation.getStatus().name(),
                reservation.getSpecialRequests(),
                reservation.getCustomer().getName(),
                reservation.getCustomer().getEmail()
        );
    }
}
