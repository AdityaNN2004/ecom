package com.ecom.exception;

public class OrderNotFoundException extends RuntimeException { // <-- Change this line
	public OrderNotFoundException(Long  id) {
		super("Order not found ID: "+id);
	}
	public OrderNotFoundException(String message) {
        super(message);
    }
}