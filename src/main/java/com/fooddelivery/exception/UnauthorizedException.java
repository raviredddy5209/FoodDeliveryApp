package com.fooddelivery.exception;
//Thrown when user tries to access something they don't own
//Example: restaurant owner trying to update another owner's restaurant
//Example: customer trying to cancel someone else's order
public class UnauthorizedException extends RuntimeException{
public UnauthorizedException(String message) {
	super(message);
}
}
