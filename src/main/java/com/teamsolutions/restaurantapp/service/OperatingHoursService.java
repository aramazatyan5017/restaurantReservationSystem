package com.teamsolutions.restaurantapp.service;

import com.teamsolutions.restaurantapp.domain.request.OperatingHoursRequest;
import com.teamsolutions.restaurantapp.domain.response.OperatingHoursResponse;
import com.teamsolutions.restaurantapp.entity.OperatingHours;
import com.teamsolutions.restaurantapp.entity.Restaurant;
import com.teamsolutions.restaurantapp.exception.BadRequestException;
import com.teamsolutions.restaurantapp.exception.ResourceNotFoundException;
import com.teamsolutions.restaurantapp.repository.OperatingHoursRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author aram.azatyan | 3/12/2026 11:41 AM
 */
@Service
public class OperatingHoursService extends BaseRestaurantService {

    @Autowired
    private OperatingHoursRepository operatingHoursRepository;

    public List<OperatingHoursResponse> getRestaurantOperatingHours(Long restaurantId) {
        return operatingHoursRepository.findByRestaurantId(restaurantId)
                                       .stream()
                                       .map(this::mapToResponse)
                                       .toList();
    }

    @Transactional
    public List<OperatingHoursResponse> createOperatingHours(Long restaurantId, List<OperatingHoursRequest> request, Long ownerId) {
        if (request.isEmpty()) {
            return new ArrayList<>();
        }

        if (request.size() > 7) {
            throw new BadRequestException("You can only add up to 7 operating hours");
        }

        if (request.stream().map(OperatingHoursRequest::dayOfWeek).distinct().count() != request.size()) {
            throw new BadRequestException("Found multiple Operating hours with the same day of week");
        }

        Restaurant restaurant = getOwnedRestaurant(restaurantId, ownerId);

        List<OperatingHoursResponse> responseList = new ArrayList<>();

        Set<DayOfWeek> dayOfWeekSet = restaurant.getOperatingHours()
                                                .stream()
                                                .map(OperatingHours::getDayOfWeek)
                                                .collect(Collectors.toSet());

        for (OperatingHoursRequest operatingHoursRequest : request) {
            if (dayOfWeekSet.contains(operatingHoursRequest.dayOfWeek())) {
                throw new BadRequestException("Operation Hours with specified day of week already exists");
            }

            if (operatingHoursRequest.openTime().isAfter(operatingHoursRequest.closeTime())) {
                throw new BadRequestException("Open time cannot be after close time");
            }

            OperatingHours operatingHours = OperatingHours.builder()
                    .restaurant(restaurant)
                    .dayOfWeek(operatingHoursRequest.dayOfWeek())
                    .openTime(operatingHoursRequest.openTime())
                    .closeTime(operatingHoursRequest.closeTime())
                    .closed(operatingHoursRequest.closed())
                    .build();

            operatingHours = operatingHoursRepository.save(operatingHours);
            responseList.add(mapToResponse(operatingHours));
        }

        return responseList;
    }

    @Transactional
    public OperatingHoursResponse updateOperatingHours(Long restaurantId, Long operatingHoursId,
                                                       OperatingHoursRequest request, Long ownerId) {
        getOwnedRestaurant(restaurantId, ownerId);

        OperatingHours operatingHours = operatingHoursRepository.findById(operatingHoursId)
                .orElseThrow(() -> new ResourceNotFoundException("Operating hours not found"));

        operatingHours.setDayOfWeek(request.dayOfWeek());
        operatingHours.setOpenTime(request.openTime());
        operatingHours.setCloseTime(request.closeTime());
        operatingHours.setClosed(request.closed());

        operatingHours = operatingHoursRepository.save(operatingHours);
        return mapToResponse(operatingHours);
    }

    @Transactional
    public void deleteOperatingHours(Long restaurantId, Long operatingHoursId, Long ownerId) {
        getOwnedRestaurant(restaurantId, ownerId);

        if (!operatingHoursRepository.existsById(operatingHoursId)) {
            throw new ResourceNotFoundException("Operating hours not found");
        }

        operatingHoursRepository.deleteById(operatingHoursId);
    }

    private OperatingHoursResponse mapToResponse(OperatingHours operatingHours) {
        return new OperatingHoursResponse(
                operatingHours.getId(),
                operatingHours.getDayOfWeek(),
                operatingHours.getOpenTime(),
                operatingHours.getCloseTime(),
                operatingHours.isClosed()
        );
    }
}
