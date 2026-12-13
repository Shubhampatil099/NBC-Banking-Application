package com.baking.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
@Data
public class TransactionDto {
	private int acccontId;
	private BigDecimal amount;
	private String trasnactionType;
	private String transactionDescription;
	private LocalDateTime transactionTime;

}
