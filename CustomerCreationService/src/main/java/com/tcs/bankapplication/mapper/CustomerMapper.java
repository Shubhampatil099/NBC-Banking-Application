package com.tcs.bankapplication.mapper;

import com.tcs.bankapplication.AccountDto.CustomerDto;
import com.tcs.bankapplication.entity.Customer;

public class CustomerMapper {

	public static Customer mapToAccount(CustomerDto accountDto) {

		Customer account = new Customer();
		account.setAccountHolderName(accountDto.getAccountHolderName());
		account.setBalance(accountDto.getBalance());
		

		return account;
	}

	public static CustomerDto mapToAccountDto(Customer account) {

		CustomerDto accountDto = new CustomerDto();
		accountDto.setAccountHolderName(account.getAccountHolderName());
		accountDto.setBalance(account.getBalance());
		accountDto.setId(account.getId());
		return accountDto;

	}
}