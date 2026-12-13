package com.baking.application.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(CustomerRecordNotFoundException.class)
	public ResponseEntity<ErrorMessage> handleCustomerNotFoundException(CustomerRecordNotFoundException ex,
			WebRequest webRequest) {
		ErrorMessage errorMessage = new ErrorMessage(ex.getMessage(), webRequest.getDescription(false),
				LocalDateTime.now(), HttpStatus.NOT_FOUND.toString());

		return new ResponseEntity<>(errorMessage, HttpStatus.NOT_FOUND);

	}

}
