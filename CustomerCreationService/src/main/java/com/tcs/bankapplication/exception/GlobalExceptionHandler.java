package com.tcs.bankapplication.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
@RestControllerAdvice
public class GlobalExceptionHandler {
	
	
	@ExceptionHandler(CustomerNotFoundException.class)
	public ResponseEntity<ErrorMessage>handleAccountNotFound(CustomerNotFoundException ex, WebRequest webRequest){
		ErrorMessage errorMessage=new ErrorMessage(
				ex.getMessage(),
				LocalDateTime.now(),
				webRequest.getDescription(false),
				HttpStatus.INTERNAL_SERVER_ERROR.toString()
				
				);
		return new ResponseEntity<ErrorMessage>(errorMessage,HttpStatus.NOT_FOUND);
		
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorMessage>handleGlobalException(Exception ex, WebRequest webRequest){
		
		ErrorMessage errorMessage=new ErrorMessage(
				ex.getMessage(),
				LocalDateTime.now(),
				webRequest.getDescription(false),
				HttpStatus.INTERNAL_SERVER_ERROR.toString()
				
				);
		return new ResponseEntity<ErrorMessage>(errorMessage,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorMessage> handleResourceNotFoundException(
	        ResourceNotFoundException ex, WebRequest webRequest) {

	    ErrorMessage errorMessage = new ErrorMessage(
	          ex.getMessage(),
	          LocalDateTime.now(),
	          webRequest.getDescription(false),
	          HttpStatus.NOT_FOUND.toString()
	    );

	    return new ResponseEntity<>(errorMessage, HttpStatus.NOT_FOUND);
	}
	

}
