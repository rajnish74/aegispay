package com.aegispay.core.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AegisPayException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public AegisPayException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
}
