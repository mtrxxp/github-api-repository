package com.mtrxxp.githubrepositoryapi;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    org.springframework.http.ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
        return org.springframework.http.ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(UnsupportedMediaTypeException.class)
    org.springframework.http.ResponseEntity<ErrorResponse> handleUnsupportedMediaType(UnsupportedMediaTypeException
                                                                                              ex) {
        ErrorResponse error = new ErrorResponse(HttpStatus.NOT_ACCEPTABLE.value(), ex.getMessage());
        return org.springframework.http.ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(error);
    }
}
