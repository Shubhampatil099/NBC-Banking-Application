package com.baking.application.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data

public class AccountDto {
	

	private long id;
	
	private String account_holder_name;
	
	private long customeId;
	
	private BigDecimal balance;
	
	private long accountNumber;

}
