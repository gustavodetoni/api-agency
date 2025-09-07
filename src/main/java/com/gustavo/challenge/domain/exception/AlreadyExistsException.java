package com.gustavo.challenge.domain.exception;

public class AlreadyExistsException extends DomainException {
    public AlreadyExistsException(String message) {
        super(message != null ? message : "Already Exists");
    }
}