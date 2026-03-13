package com.teamsolutions.restaurantapp.controller.base;

import com.teamsolutions.restaurantapp.domain.response.ApiRestResponse;
import org.springframework.http.ResponseEntity;

/**
 * @author aram.azatyan | 3/10/2026 12:25 PM
 */
public abstract class BaseController {

    protected <T> ResponseEntity<ApiRestResponse<T>> wrapResponse(T data) {
        return ResponseEntity.ok(ApiRestResponse.ok(data));
    }

    protected <T> ResponseEntity<ApiRestResponse<T>> wrapResponse(String message, T data) {
        return ResponseEntity.ok(ApiRestResponse.ok(message, data));
    }
}
