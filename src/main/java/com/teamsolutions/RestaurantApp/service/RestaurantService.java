package com.teamsolutions.RestaurantApp.service;

import com.teamsolutions.RestaurantApp.domain.request.RestaurantRequest;
import com.teamsolutions.RestaurantApp.domain.response.OperatingHoursResponse;
import com.teamsolutions.RestaurantApp.domain.response.ReservationRuleResponse;
import com.teamsolutions.RestaurantApp.domain.response.RestaurantResponse;
import com.teamsolutions.RestaurantApp.domain.response.TableResponse;
import com.teamsolutions.RestaurantApp.entity.ReservationRule;
import com.teamsolutions.RestaurantApp.entity.Restaurant;
import com.teamsolutions.RestaurantApp.entity.RestaurantTranslation;
import com.teamsolutions.RestaurantApp.entity.User;
import com.teamsolutions.RestaurantApp.entity.enums.Language;
import com.teamsolutions.RestaurantApp.entity.enums.RestaurantStatus;
import com.teamsolutions.RestaurantApp.exception.BadRequestException;
import com.teamsolutions.RestaurantApp.exception.ResourceNotFoundException;
import com.teamsolutions.RestaurantApp.repository.RestaurantRepository;
import com.teamsolutions.RestaurantApp.repository.RestaurantTranslationRepository;
import com.teamsolutions.RestaurantApp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author aram.azatyan | 3/9/2026 7:03 PM
 */
@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RestaurantTranslationRepository translationRepository;

    @Autowired
    private EmailService emailService;

    @Transactional
    public RestaurantResponse createRestaurant(RestaurantRequest request, Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Restaurant restaurant = Restaurant.builder()
                .name(request.name())
                .description(request.description())
                .address(request.address())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .cuisineType(request.cuisineType())
                .priceRange(request.priceRange())
                .phoneNumber(request.phoneNumber())
                .owner(owner)
                .build();

        restaurant = restaurantRepository.save(restaurant);

        if (request.translations() != null) {
            for (RestaurantRequest.TranslationRequest tr : request.translations()) {
                RestaurantTranslation translation = RestaurantTranslation.builder()
                        .restaurant(restaurant)
                        .language(Language.valueOf(tr.language().toUpperCase()))
                        .name(tr.name())
                        .description(tr.description())
                        .build();
                translationRepository.save(translation);
            }
        }

        return mapToResponse(restaurant);
    }

    @Transactional
    public RestaurantResponse updateRestaurant(Long restaurantId, RestaurantRequest request, Long ownerId) {
        Restaurant restaurant = getOwnedRestaurant(restaurantId, ownerId);

        restaurant.setName(request.name());
        restaurant.setDescription(request.description());
        restaurant.setAddress(request.address());
        restaurant.setLatitude(request.latitude());
        restaurant.setLongitude(request.longitude());
        restaurant.setCuisineType(request.cuisineType());
        restaurant.setPriceRange(request.priceRange());
        restaurant.setPhoneNumber(request.phoneNumber());

        restaurant = restaurantRepository.save(restaurant);
        return mapToResponse(restaurant);
    }

    public RestaurantResponse getRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        return mapToResponse(restaurant);
    }

    public Page<RestaurantResponse> searchRestaurants(String name, String cuisineType,
                                                      Integer priceRange, Pageable pageable) {
        return restaurantRepository.searchRestaurants(name, cuisineType, priceRange, pageable)
                .map(this::mapToResponse);
    }

    public List<RestaurantResponse> getOwnerRestaurants(Long ownerId) {
        return restaurantRepository.findByOwnerIdAndDeletedFalse(ownerId)
                                   .stream()
                                   .map(this::mapToResponse)
                                   .collect(Collectors.toList());
    }

    public Page<RestaurantResponse> getPendingRestaurants(Pageable pageable) {
        return restaurantRepository.findByStatusAndDeletedFalse(RestaurantStatus.PENDING_APPROVAL, pageable)
                                   .map(this::mapToResponse);
    }

    @Transactional
    public RestaurantResponse approveRestaurant(Long id, boolean approved) {
        Restaurant restaurant = restaurantRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        restaurant.setStatus(approved ? RestaurantStatus.APPROVED : RestaurantStatus.REJECTED);
        restaurant = restaurantRepository.save(restaurant);

        emailService.sendRestaurantApprovalNotification(
                restaurant.getOwner().getEmail(),
                restaurant.getName(),
                approved,
                restaurant.getOwner().getPreferredLanguage());

        return mapToResponse(restaurant);
    }

    @Transactional
    public void deleteRestaurant(Long restaurantId, Long ownerId) {
        Restaurant restaurant = getOwnedRestaurant(restaurantId, ownerId);
        restaurant.setDeleted(true);
        restaurantRepository.save(restaurant);
    }

    private Restaurant getOwnedRestaurant(Long restaurantId, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findByIdAndDeletedFalse(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        if (!restaurant.getOwner().getId().equals(ownerId)) {
            throw new BadRequestException("You do not own this restaurant");
        }
        return restaurant;
    }

    private RestaurantResponse mapToResponse(Restaurant r) {
        List<OperatingHoursResponse> hours = r.getOperatingHours().stream()
                .map(h -> new OperatingHoursResponse(
                        h.getId(),
                        h.getDayOfWeek().name(),
                        h.getOpenTime(),
                        h.getCloseTime(),
                        h.isClosed()
                ))
                .collect(Collectors.toList());

        List<TableResponse> tables = r.getTables().stream()
                .filter(t -> !t.isDeleted())
                .map(t -> new TableResponse(
                        t.getId(),
                        t.getTableNumber(),
                        t.getMinCapacity(),
                        t.getMaxCapacity(),
                        t.getZone().name(),
                        t.isActive()
                ))
                .collect(Collectors.toList());

        ReservationRuleResponse ruleResponse = null;
        if (r.getReservationRule() != null) {
            ReservationRule rule = r.getReservationRule();
            ruleResponse = new ReservationRuleResponse(
                    rule.getSlotDurationMinutes(),
                    rule.getBufferMinutes(),
                    rule.getMaxAdvanceDays(),
                    rule.getCancellationWindowHours()
            );
        }

        return new RestaurantResponse(
                r.getId(),
                r.getName(),
                r.getDescription(),
                r.getAddress(),
                r.getLatitude(),
                r.getLongitude(),
                r.getCuisineType(),
                r.getPriceRange(),
                r.getPhoneNumber(),
                r.getStatus().name(),
                r.getAverageRating(),
                r.getReviewCount(),
                r.isManualApproval(),
                hours,
                tables,
                ruleResponse
        );
    }
}
