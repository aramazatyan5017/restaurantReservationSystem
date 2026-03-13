package com.teamsolutions.restaurantapp.service;

import com.teamsolutions.restaurantapp.domain.request.TableRequest;
import com.teamsolutions.restaurantapp.domain.response.TableResponse;
import com.teamsolutions.restaurantapp.entity.Restaurant;
import com.teamsolutions.restaurantapp.entity.RestaurantTable;
import com.teamsolutions.restaurantapp.exception.BadRequestException;
import com.teamsolutions.restaurantapp.exception.ResourceNotFoundException;
import com.teamsolutions.restaurantapp.repository.RestaurantTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author aram.azatyan | 3/9/2026 7:03 PM
 */
@Service
public class TableService extends BaseRestaurantService {

    @Autowired
    private RestaurantTableRepository tableRepository;

    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        return tableRepository.findByRestaurantIdAndActiveTrue(restaurantId)
                              .stream()
                              .map(this::mapToResponse)
                              .toList();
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
                .zone(request.zone())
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
        table.setZone(request.zone());

        table = tableRepository.save(table);
        return mapToResponse(table);
    }

    @Transactional
    public void deleteTable(Long restaurantId, Long tableId, Long ownerId) {
        getOwnedRestaurant(restaurantId, ownerId);

        if (!tableRepository.existsById(tableId)) {
            throw new ResourceNotFoundException("Table not found");
        }

        tableRepository.deleteById(tableId);

//        RestaurantTable table = tableRepository.findById(tableId)
//                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
//
//        table.setDeleted(true);
//        table.setActive(false);
//        tableRepository.save(table);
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
