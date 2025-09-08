package com.gustavo.challenge.domain.exception;

import org.springframework.http.HttpStatus;

public class AlreadyExistsException extends BusinessException {
    public AlreadyExistsException(String message) {
        super(message != null ? message : "Already Exists", HttpStatus.CONFLICT, "ALREADY_EXISTS");
    }
}