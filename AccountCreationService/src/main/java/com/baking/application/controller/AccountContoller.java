package com.baking.application.controller;

import java.util.List;

import javax.security.auth.login.AccountNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.baking.application.dto.AccountDto;
import com.baking.application.service.AccountServiceImpl;

@RequestMapping("api/account")
@Controller
public class AccountContoller {
    
	@Autowired
	private AccountServiceImpl accountServiceImpl;

	@PostMapping("/create")
	public ResponseEntity<AccountDto> createAccount(@RequestBody AccountDto accountDto) throws AccountNotFoundException {
		AccountDto accDto = accountServiceImpl.createAccountNumber(accountDto);

		return new ResponseEntity<>(accDto, HttpStatus.OK);
	}
	
	@GetMapping("/{Id}")
	public ResponseEntity<List<AccountDto>>getAccountDetails(@PathVariable("Id") long account_number){
		List<AccountDto> accountDto=accountServiceImpl.getAccountDetais(account_number);
		return new ResponseEntity(accountDto,HttpStatus.OK);
		
	}

}
