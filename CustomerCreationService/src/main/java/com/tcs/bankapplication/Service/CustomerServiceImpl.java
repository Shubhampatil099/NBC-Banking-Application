package com.tcs.bankapplication.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.catalina.mapper.Mapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tcs.bankapplication.AccountDto.CustomerDto;
import com.tcs.bankapplication.Repository.CustomerRepository;
import com.tcs.bankapplication.entity.Customer;
import com.tcs.bankapplication.exception.CustomerNotFoundException;
import com.tcs.bankapplication.exception.GlobalExceptionHandler;
import com.tcs.bankapplication.mapper.CustomerMapper;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CustomerServiceImpl implements CustomerService {
 
	  

	
	private CustomerRepository customerRepository;
	
	
	private ModelMapper modelMapper;

 

	@Override
	public CustomerDto CreateCustomer(CustomerDto accountDto) {
		
		//Without model Mapper 
		/*
		 * Account account = AccountMapper.mapToAccount(accountDto); 
		 * Account savedAccount = accountRepository.save(account); return
		 * AccountMapper.mapToAccountDto(savedAccount);
		 */
		
		
		//By using model mapper
		Customer account=modelMapper.map(accountDto,Customer.class);
		Customer savedAccount=customerRepository.save(account);
		return  modelMapper.map(savedAccount, CustomerDto.class);
	}

	@Override
	public CustomerDto getCustomer(Long customerId) {

		//without using model mapper
		/*
		 * Account account = accountRepository.findById(id) .orElseThrow(() -> new
		 * RuntimeException("Account not found: " + id)); return
		 * AccountMapper.mapToAccountDto(account);
		 */
		
		//with using model mapper
		Customer account=customerRepository.findByCustomerId(customerId).orElseThrow(()->new CustomerNotFoundException("Not found this acccount: "+customerId));
		return modelMapper.map(account, CustomerDto.class);
	}

	@Override
	public List<CustomerDto> getAllCustomerDetails() {
		
		//Without using model mapper
		/*
		 * List<Account> account = accountRepository.findAll(); return
		 * account.stream().map(AccountMapper::mapToAccountDto).collect(Collectors.
		 * toList());
		 */
		List<Customer> customers=customerRepository.findAll();
		return customers.stream().map(customer->modelMapper.map(customer, CustomerDto.class)).toList();

	}

	@Override
	public boolean deleteCustomer(long customerId) {
		// TODO Auto-generated method stub
		boolean flag = false;
		if (customerRepository.existsById(customerId)) {
			customerRepository.deleteById(customerId);
			flag = true;
		} else {
			new RuntimeException(" customer does not exist");
		}
		return flag;

	}

	@Override
	public CustomerDto updateCustomerDetails(long id, CustomerDto customerDto) {
		Customer customer = customerRepository.findById(id).orElseThrow(() ->new CustomerNotFoundException("Not found: "+id));
		customer.setAccountHolderName(customerDto.getAccountHolderName());
		customer.setBalance(customerDto.getBalance());
		customer.setCustomerId(customerDto.getCustomerId());
		customer.setId(customerDto.getId());
		
		Customer updatedAccount=customerRepository.save(customer);
		return modelMapper.map(updatedAccount, CustomerDto.class);
	
	}

}
