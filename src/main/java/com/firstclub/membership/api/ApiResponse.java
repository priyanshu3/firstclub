package com.firstclub.membership.api;

public final class ApiResponse<T> {
    private final boolean success;
    private final T data;
    private final String errorMessage;

    private ApiResponse(boolean success, T data, String errorMessage) {
        this.success = success;
        this.data = data;
        this.errorMessage = errorMessage;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, null, message);
    }


    public T getData() {
        return data;
    }


    @Override
    public String toString() {
        return success ? "OK: " + data : "ERROR: " + errorMessage;
    }
}
