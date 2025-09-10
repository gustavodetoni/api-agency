package com.gustavo.challenge.infrastructure.config;

import com.gustavo.challenge.domain.exception.AlreadyExistsException;
import com.gustavo.challenge.domain.exception.BusinessException;
import com.gustavo.challenge.infrastructure.web.dto.response.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(BusinessException.class)
        public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
                log.error("Erro de negócio: {}", ex.getMessage(), ex);
                ErrorResponse error = new ErrorResponse(
                                ex.getErrorCode(),
                                ex.getMessage(),
                                ex.getStatus().value(),
                                LocalDateTime.now());
                return ResponseEntity.status(ex.getStatus())
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(error);
        }

        @ExceptionHandler(AlreadyExistsException.class)
        public ResponseEntity<ErrorResponse> handleAlreadyExistsException(AlreadyExistsException ex) {
                log.error("Erro de conflito: {}", ex.getMessage(), ex);
                ErrorResponse error = new ErrorResponse(
                                "ALREADY_EXISTS",
                                ex.getMessage(),
                                HttpStatus.CONFLICT.value(),
                                LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(error);
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
                log.error("Erro de acesso negado: {}", ex.getMessage(), ex);
                ErrorResponse error = new ErrorResponse(
                                "ACCESS_DENIED",
                                "Acesso negado. Você não tem permissão para acessar este recurso.",
                                HttpStatus.FORBIDDEN.value(),
                                LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(error);
        }

        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
                log.error("Erro de autenticação: {}", ex.getMessage(), ex);
                ErrorResponse error = new ErrorResponse(
                                "AUTHENTICATION_FAILED",
                                "Falha na autenticação. Verifique suas credenciais.",
                                HttpStatus.UNAUTHORIZED.value(),
                                LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(error);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
                log.error("Erro interno: {}", ex.getMessage(), ex);
                ErrorResponse error = new ErrorResponse(
                                "INTERNAL_SERVER_ERROR",
                                "Erro interno do servidor. Tente novamente mais tarde.",
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(error);
        }
}