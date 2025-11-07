package com.ra.project.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AppException extends RuntimeException {
    private final HttpStatus status;
    private final String error;

    public AppException(HttpStatus status, String message, String error) {
        super(message);
        this.status = status;
        this.error = error;
    }
}
