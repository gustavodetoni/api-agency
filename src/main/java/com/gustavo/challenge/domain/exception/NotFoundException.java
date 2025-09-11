package com.gustavo.challenge.domain.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends DomainException {
    public NotFoundException(String message) {
        super(message != null ? message : "Not Found", HttpStatus.NOT_FOUND, "NOT_FOUND");
    }
}