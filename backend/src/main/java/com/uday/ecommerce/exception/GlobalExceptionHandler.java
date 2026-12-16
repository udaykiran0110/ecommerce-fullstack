package com.uday.ecommerce.exception;

import java.util.Map;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {


    //Handles PRODUCT/ RESOURCE NOT FOUND EXCEPTION

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleResourceNotFound(
        ResourceNotFoundException ex) {

            Map<String,Object> error = new LinkedHashMap<>();

            error.put("timestamp",LocalDateTime.now());
            error.put("status",HttpStatus.NOT_FOUND.value());
            error.put("error","not found");
            error.put("message",ex.getMessage());
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);


        }



    //Handles Validation errors

    @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String,Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
            Map<String,Object> error = new LinkedHashMap<>();
            error.put("timestamp",LocalDateTime.now());
            error.put("status",HttpStatus.BAD_REQUEST.value());
            error.put("error","Bad Request");

            Map<String,String> validationErrors = new LinkedHashMap<>();
            ex.getBindingResult().getFieldErrors().forEach(fieldError -> {
                validationErrors.put(
                    fieldError.getField(),
                     fieldError.getDefaultMessage());
            });
            error.put("validationErrors", validationErrors);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<Map<String,Object>> handleIllegalArgument(IllegalArgumentException ex) {
            Map<String,Object> error = new LinkedHashMap<>();
            error.put("timestamp",LocalDateTime.now());
            error.put("status",HttpStatus.BAD_REQUEST.value());
            error.put("error","Bad Request");
            error.put("message",ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        @ExceptionHandler(EmailAlreadyExistsException.class)
public ResponseEntity<Map<String, Object>> handleEmailAlreadyExists(
        EmailAlreadyExistsException ex) {

    Map<String, Object> error = new LinkedHashMap<>();

    error.put("timestamp", LocalDateTime.now());
    error.put("status", HttpStatus.CONFLICT.value());
    error.put("error", "Conflict");
    error.put("message", ex.getMessage());

    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
}
@ExceptionHandler(BadCredentialsException.class)
public ResponseEntity<String> handleBadCredentials(
        BadCredentialsException ex) {

    return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body("Invalid email or password");
}
    

    
}