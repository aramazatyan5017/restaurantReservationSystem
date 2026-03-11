package com.teamsolutions.RestaurantApp.service;

import com.teamsolutions.RestaurantApp.domain.request.TableRequest;
import com.teamsolutions.RestaurantApp.domain.response.TableResponse;
import com.teamsolutions.RestaurantApp.entity.Restaurant;
import com.teamsolutions.RestaurantApp.entity.RestaurantTable;
import com.teamsolutions.RestaurantApp.entity.enums.TableZone;
import com.teamsolutions.RestaurantApp.exception.BadRequestException;
import com.teamsolutions.RestaurantApp.exception.ResourceNotFoundException;
import com.teamsolutions.RestaurantApp.repository.RestaurantRepository;
import com.teamsolutions.RestaurantApp.repository.RestaurantTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author aram.azatyan | 3/9/2026 7:03 PM
 */
@Service
public class TableService {

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        return tableRepository.findByRestaurantIdAndActiveTrue(restaurantId)
                              .stream()
                              .map(this::mapToResponse)
                              .collect(Collectors.toList());
    }

    @Transactional
    public TableResponse createTable(Long restaurantId, TableRequest request, Long ownerId) {
        Restaurant restaurant = getOwnedRestaurant(restaurantId, ownerId);

        if (request.minCapacity() > request.maxCapacity()) {
            throw new BadRequestException("Min capacity cannot exceed max capacity");
        }

        RestaurantTable table = RestaurantTable.builder()
                .restaurant(restaurant)
                .tableNumber(request.tableNumber())
                .minCapacity(request.minCapacity())
                .maxCapacity(request.maxCapacity())
                .zone(TableZone.valueOf(request.zone().toUpperCase()))
                .build();

        table = tableRepository.save(table);
        return mapToResponse(table);
    }

    @Transactional
    public TableResponse updateTable(Long restaurantId, Long tableId, TableRequest request, Long ownerId) {
        getOwnedRestaurant(restaurantId, ownerId);

        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        table.setTableNumber(request.tableNumber());
        table.setMinCapacity(request.minCapacity());
        table.setMaxCapacity(request.maxCapacity());
        table.setZone(TableZone.valueOf(request.zone().toUpperCase()));

        table = tableRepository.save(table);
        return mapToResponse(table);
    }

    @Transactional
    public void deleteTable(Long restaurantId, Long tableId, Long ownerId) {
        getOwnedRestaurant(restaurantId, ownerId);

        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        table.setDeleted(true);
        table.setActive(false);
        tableRepository.save(table);
    }

    private Restaurant getOwnedRestaurant(Long restaurantId, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findByIdAndDeletedFalse(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (!restaurant.getOwner().getId().equals(ownerId)) {
            throw new BadRequestException("You do not own this restaurant");
        }

        return restaurant;
    }

    private TableResponse mapToResponse(RestaurantTable t) {
        return new TableResponse(
                t.getId(),
                t.getTableNumber(),
                t.getMinCapacity(),
                t.getMaxCapacity(),
                t.getZone().name(),
                t.isActive()
        );
    }
}
