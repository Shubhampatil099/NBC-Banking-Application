package com.tcs.bankapplication.exception;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ErrorMessage {
	private String message;
	private LocalDateTime localDateTime;
	private String path;
	private String httpStatus;
	

}
