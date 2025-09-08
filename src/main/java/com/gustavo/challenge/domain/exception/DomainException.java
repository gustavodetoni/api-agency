package com.gustavo.challenge.domain.exception;

import org.springframework.http.HttpStatus;

public abstract class DomainException extends BusinessException {
    protected DomainException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "DOMAIN_ERROR");
    }

    protected DomainException(String message, HttpStatus status, String errorCode) {
        super(message, status, errorCode);
    }

    protected DomainException(String message, Throwable cause) {
        super(message, HttpStatus.BAD_REQUEST, "DOMAIN_ERROR");
        initCause(cause);
    }
}