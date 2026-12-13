package com.baking.application.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.security.auth.login.AccountNotFoundException;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.baking.application.dto.AccountDto;
import com.baking.application.dto.CustomerDto;
import com.baking.application.entity.Account;
import com.baking.application.exception.CustomerRecordNotFoundException;
import com.baking.application.exception.GlobalExceptionHandler;
import com.baking.application.repository.AccountRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AccountServiceImpl implements AccountService {

	private ModelMapper modelMapper;

	private AccountRepository accountRepository;

	private WebClient.Builder webClient;

	@Override
	public AccountDto createAccountNumber(AccountDto accountDto) throws AccountNotFoundException {

		if (accountDto == null) {
			throw new AccountNotFoundException("Account not found" + accountDto.getAccountNumber());
		}

		CustomerDto customerDto = null;

		try {

			customerDto = webClient.build().get().uri("http://CUSTOMER-SERVICE/api/customer/" + accountDto.getCustomeId())
					.retrieve().bodyToMono(CustomerDto.class).block();

		} catch (WebClientResponseException.NotFound ex) {
			throw new CustomerRecordNotFoundException("Custome Record not Found : " + accountDto.getCustomeId());
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		Account account = modelMapper.map(accountDto, Account.class);
		Long accountnumber = accountRepository.generateAccountNumber();
		account.setAccount_holder_name(accountDto.getAccount_holder_name());
		if (accountDto.getBalance() == null) {
			account.setBalance(customerDto.getBalance());
		} else {
			account.setBalance(customerDto.getBalance().add(accountDto.getBalance()));
		}

		account.setCustomeId(customerDto.getCustomerId());
		account.setAccountNumber(accountnumber);

		Account savedAccount = accountRepository.save(account);

		return modelMapper.map(savedAccount, AccountDto.class);

	}

	@Override
	public List <AccountDto>getAccountDetais(long account_number) {
		// TODO Auto-generated method stub
		List<Account> account=accountRepository.findByAccountNumber(account_number);		
		
		return account.stream()
        .map(acc -> modelMapper.map(acc, AccountDto.class))
        .collect(Collectors.toList());
	}

}
