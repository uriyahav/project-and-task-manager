package com.example.taskmanager.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(NotFoundException.class) public ResponseEntity<?> handleNotFound(NotFoundException ex){ return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage())); }
    @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex){
        Map<String,String> errors=new HashMap<>(); ex.getBindingResult().getFieldErrors().forEach(e->errors.put(e.getField(), e.getDefaultMessage())); return ResponseEntity.badRequest().body(Map.of("errors",errors));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleUnreadable(HttpMessageNotReadableException ex){
        Throwable cause = ex.getCause();
        if (cause instanceof InvalidFormatException ife && ife.getTargetType().isEnum()){
            String allowed = Arrays.stream(ife.getTargetType().getEnumConstants()).map(Object::toString).collect(Collectors.joining(", "));
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Invalid value for " + ife.getPathReference(),
                    "allowedValues", allowed));
        }
        return ResponseEntity.badRequest().body(Map.of("message","Malformed request body"));
    }
    @ExceptionHandler(AccessDeniedException.class) public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex){ return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message","Access Denied")); }
    @ExceptionHandler(Exception.class) public ResponseEntity<?> handleGeneric(Exception ex){ return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", ex.getMessage())); }
}
