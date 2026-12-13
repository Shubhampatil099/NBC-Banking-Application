package com.tcs.bankapplication.exception;

public class CustomerNotFoundException extends RuntimeException {
	
	public CustomerNotFoundException(String msg){
		super(msg);
	}

}
