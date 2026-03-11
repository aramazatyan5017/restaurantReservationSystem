package com.teamsolutions.RestaurantApp.domain.response;

/**
 * @author aram.azatyan | 3/9/2026 5:09 PM
 */
public record ApiRestResponse<T>(
        boolean success,
        String message,
        T data) {

    public static <T> ApiRestResponse<T> ok(T data) {
        return new ApiRestResponse<>(true, null, data);
    }

    public static <T> ApiRestResponse<T> ok(String message, T data) {
        return new ApiRestResponse<>(true, message, data);
    }

    public static <T> ApiRestResponse<T> error(String message) {
        return new ApiRestResponse<>(false, message, null);
    }
}
