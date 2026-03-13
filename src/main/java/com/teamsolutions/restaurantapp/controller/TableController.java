package com.teamsolutions.restaurantapp.controller;

import com.teamsolutions.restaurantapp.controller.base.BaseController;
import com.teamsolutions.restaurantapp.domain.request.TableRequest;
import com.teamsolutions.restaurantapp.domain.response.ApiRestResponse;
import com.teamsolutions.restaurantapp.domain.response.TableResponse;
import com.teamsolutions.restaurantapp.security.UserPrincipal;
import com.teamsolutions.restaurantapp.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author aram.azatyan | 3/9/2026 7:01 PM
 */
@RestController
@RequestMapping("/api/restaurants/{restaurantId}/tables")
@Tag(name = "Tables", description = "Restaurant table management")
public class TableController extends BaseController {

    @Autowired
    private TableService tableService;

    @Operation(summary = "List restaurant tables", description = "Get all tables for a restaurant")
    @GetMapping
    public ResponseEntity<ApiRestResponse<List<TableResponse>>> getTables(@PathVariable Long restaurantId) {
        return wrapResponse(tableService.getRestaurantTables(restaurantId));
    }

    @Operation(summary = "Add a table", description = "Add a new table to the restaurant (owner only)")
    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<TableResponse>> createTable(
            @PathVariable Long restaurantId,
            @Valid @RequestBody TableRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse("Table created", tableService.createTable(restaurantId, request, currentUser.getId()));
    }

    @Operation(summary = "Update a table", description = "Update table details (owner only)")
    @PutMapping("/{tableId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<TableResponse>> updateTable(
            @PathVariable Long restaurantId,
            @PathVariable Long tableId,
            @Valid @RequestBody TableRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return wrapResponse(tableService.updateTable(restaurantId, tableId, request, currentUser.getId()));
    }

    @Operation(summary = "Delete a table", description = "Remove a table from the restaurant (owner only)")
    @DeleteMapping("/{tableId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<ApiRestResponse<Void>> deleteTable(
            @PathVariable Long restaurantId,
            @PathVariable Long tableId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        tableService.deleteTable(restaurantId, tableId, currentUser.getId());
        return wrapResponse("Table deleted", null);
    }
}
