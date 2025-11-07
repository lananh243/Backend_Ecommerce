package com.ra.project.dto.response;

import lombok.*;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BaseResponse<T> {
    private int statusCode;
    private String message;
    private String error;
    private T data;
    private Map<String, String> errors;

    // ✅ Response thành công
    public static <T> BaseResponse<T> success(int statusCode, String message, T data) {
        return BaseResponse.<T>builder()
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .build();
    }

    // ✅ Response lỗi tổng quát
    public static <T> BaseResponse<T> error(int statusCode, String message, String error) {
        return BaseResponse.<T>builder()
                .statusCode(statusCode)
                .message(message)
                .error(error)
                .build();
    }

    // ✅ Response lỗi validate (field)
    public static <T> BaseResponse<T> validationError(Map<String, String> errors) {
        return BaseResponse.<T>builder()
                .statusCode(400)
                .message("Dữ liệu không hợp lệ")
                .error("Validation Failed")
                .errors(errors)
                .build();
    }
}
