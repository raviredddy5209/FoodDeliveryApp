package com.fooddelivery.exception;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

//Global error handling — one place handles all errors across all controllers.
//without this spring returns ugly 500n stack traces to the frontend
//clean jsonresponses
@RestControllerAdvice
public class GlobalExceptionHandler {


	// ── Handle ResourceNotFoundException
	// Thrown when entity not found in DB
	// Returns 404 NOT FOUND
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex){
		return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
	}


	// ── Handle BadRequestException ────────────────────────────────────
	// Thrown for invalid operations (e.g. cancel a DELIVERED order)
	// Returns 400 BAD REQUEST
	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<Map<String, Object>> handleBadRequest(BadRequestException ex){
		return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	// ── Handle UnauthorizedException ──────────────────────────────────
	// Thrown when user tries to access something they don't own
	// Returns 403 FORBIDDEN
	@ExceptionHandler(UnauthorizedException.class)
	public ResponseEntity<Map<String, Object>> handleUnauthorized(UnauthorizedException ex) {
		return buildError(HttpStatus.FORBIDDEN, ex.getMessage());
	}
	
	  // ── Handle any other RuntimeException ────────────────────────────
    // Catch-all for unexpected errors
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException ex) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

	// Build a consistent JSON error response
	// { "status": 404, "error": "Order not found", "timestamp": "..." }
	private ResponseEntity<Map<String, Object>> buildError(HttpStatus status, String message) {
		// TODO Auto-generated method stub
		Map<String, Object> body = new HashMap<>();
		body.put("status", status.value());
		body.put("error", message);
		body.put("timestamp", LocalDateTime.now().toString());
		return ResponseEntity.status(status).body(body);
	}
}
