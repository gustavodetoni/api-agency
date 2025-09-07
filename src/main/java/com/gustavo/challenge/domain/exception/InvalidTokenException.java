package com.gustavo.challenge.domain.exception;

public class InvalidTokenException extends DomainException {
    public InvalidTokenException(String message) {
        super(message != null ? message : "Invalid Token");
    }
}