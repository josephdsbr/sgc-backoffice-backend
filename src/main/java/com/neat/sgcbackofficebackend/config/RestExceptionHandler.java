package com.neat.sgcbackofficebackend.config;

import com.neat.sgcbackofficebackend.service.InvalidAttendanceStatusException;
import com.neat.sgcbackofficebackend.service.InvalidCredentialsException;
import com.neat.sgcbackofficebackend.service.AttendanceConflictException;
import com.neat.sgcbackofficebackend.service.AttendancePrerequisiteException;
import com.neat.sgcbackofficebackend.service.AttendanceValidationException;
import com.neat.sgcbackofficebackend.service.RbacValidationException;
import com.neat.sgcbackofficebackend.service.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "message", ex.getMessage(),
                        "path", request.getDescription(false).replace("uri=", ""),
                        "timestamp", Instant.now().toString()
                ));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCredentials(InvalidCredentialsException ex, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message", ex.getMessage(),
                        "path", request.getDescription(false).replace("uri=", ""),
                        "timestamp", Instant.now().toString()
                ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "message", ex.getMessage() != null ? ex.getMessage() : "Forbidden",
                        "path", request.getDescription(false).replace("uri=", ""),
                        "timestamp", Instant.now().toString()
                ));
    }

    @ExceptionHandler(AttendanceConflictException.class)
    public ResponseEntity<Map<String, Object>> handleAttendanceConflict(AttendanceConflictException ex, WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("message", ex.getMessage());
        body.put("path", request.getDescription(false).replace("uri=", ""));
        body.put("timestamp", Instant.now().toString());
        if (ex.getValidationEventId() != null) {
            body.put("validationEventId", ex.getValidationEventId().toString());
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(AttendancePrerequisiteException.class)
    public ResponseEntity<Map<String, Object>> handleAttendancePrerequisite(AttendancePrerequisiteException ex, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(Map.of(
                        "message", ex.getMessage(),
                        "path", request.getDescription(false).replace("uri=", ""),
                        "timestamp", Instant.now().toString()
                ));
    }

    @ExceptionHandler(AttendanceValidationException.class)
    public ResponseEntity<Map<String, Object>> handleAttendanceValidation(AttendanceValidationException ex, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(Map.of(
                        "message", ex.getMessage(),
                        "path", request.getDescription(false).replace("uri=", ""),
                        "timestamp", Instant.now().toString()
                ));
    }

    @ExceptionHandler(RbacValidationException.class)
    public ResponseEntity<Map<String, Object>> handleRbacValidation(RbacValidationException ex, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(Map.of(
                        "message", ex.getMessage(),
                        "path", request.getDescription(false).replace("uri=", ""),
                        "timestamp", Instant.now().toString()
                ));
    }

    @ExceptionHandler(InvalidAttendanceStatusException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidAttendanceStatus(InvalidAttendanceStatusException ex, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(Map.of(
                        "message", ex.getMessage(),
                        "path", request.getDescription(false).replace("uri=", ""),
                        "timestamp", Instant.now().toString()
                ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "message", ex.getMessage(),
                        "path", request.getDescription(false).replace("uri=", ""),
                        "timestamp", Instant.now().toString()
                ));
    }
}
