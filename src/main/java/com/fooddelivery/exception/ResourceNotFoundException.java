package com.fooddelivery.exception;
 
//Thrown when something is not found in DB
//Example: orderRepo.findById(999) → not found → throw this
//GlobalExceptionHandler catches it → returns 404 JSON
public class ResourceNotFoundException extends RuntimeException {
 public ResourceNotFoundException(String message) {
     super(message);
     // message = "Order not found with id: 999"
 }
}