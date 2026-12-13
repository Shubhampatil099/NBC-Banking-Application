package com.tcs.bankapplication.Service;

import java.util.List;

import com.tcs.bankapplication.AccountDto.CustomerDto;

public interface CustomerService {
	
	CustomerDto CreateCustomer(CustomerDto accountDto);
	
	CustomerDto getCustomer(Long customerId);
	
	List<CustomerDto>getAllCustomerDetails();
	
	boolean deleteCustomer(long customerId);
	
	CustomerDto updateCustomerDetails(long id,CustomerDto accountDto);
	
}
