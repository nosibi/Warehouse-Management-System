package com.nosibi.wms.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        return createErrorResponse(HttpStatus.CONFLICT, e);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(value = IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(InvalidRoleException e) {
        return createErrorResponse(HttpStatus.CONFLICT, e);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(value = AlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyExistsException(AlreadyExistsException e) {
        return createErrorResponse(HttpStatus.CONFLICT, e);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(value = NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(NotFoundException e) {
        return createErrorResponse(HttpStatus.NOT_FOUND, e);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(value = InsufficientStockException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientStockException(InsufficientStockException e) {
        return createErrorResponse(HttpStatus.CONFLICT,e);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(value = AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException e) {
        return createErrorResponse(HttpStatus.FORBIDDEN,e);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(value = InvalidRoleException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(InvalidRoleException e) {
        return createErrorResponse(HttpStatus.CONFLICT,e);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(value = NotApprovedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(NotApprovedException e) {
        return createErrorResponse(HttpStatus.FORBIDDEN,e);
    }

    private ResponseEntity<ErrorResponse> createErrorResponse(HttpStatus status, Exception e) {
        return ResponseEntity.status(status).body(new ErrorResponse(status, e.getMessage()));
    }
}