package com.fooddelivery.exception;

public class BadRequestException  extends RuntimeException{

	// Thrown for invalid business logic operations
	// Example: cancelling an order that is already DELIVERED
	// Example: ordering from a closed restaurant
	public     BadRequestException(String message) {
		// TODO Auto-generated constructor stub
	super(message);
	 
	}

}
