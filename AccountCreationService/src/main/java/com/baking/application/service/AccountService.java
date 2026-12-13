package com.baking.application.service;

import java.util.List;

import javax.security.auth.login.AccountNotFoundException;

import com.baking.application.dto.AccountDto;

public interface AccountService {
	
	public AccountDto createAccountNumber(AccountDto accountDto) throws AccountNotFoundException;
	
	
	public List<AccountDto> getAccountDetais(long account_number);

}
