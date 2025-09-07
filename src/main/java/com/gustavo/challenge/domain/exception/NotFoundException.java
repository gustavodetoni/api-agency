package com.gustavo.challenge.domain.exception;

public class NotFoundException extends DomainException {
    public NotFoundException(String message) {
        super(message != null ? message : "Not Found");
    }
}