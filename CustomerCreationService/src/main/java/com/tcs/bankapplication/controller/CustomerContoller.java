package com.tcs.bankapplication.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tcs.bankapplication.AccountDto.CustomerDto;
import com.tcs.bankapplication.Repository.CustomerRepository;
import com.tcs.bankapplication.Service.CustomerServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("api/customer")

@Tag(name = "Crud API Resource",
		description = "Create, update, delete and get Customer details")

public class CustomerContoller {

	@Autowired
	private CustomerServiceImpl customerService;

	
	@Operation(summary = "Create Customer Rest API",
			description = " Create Rest API is used to save customer in a database")
	@ApiResponse(responseCode = "201",
	description="HTTP status 201 created")
	
	@PostMapping("/create")
	public ResponseEntity<CustomerDto> CreateUser(@RequestBody CustomerDto customerDto) {

		CustomerDto savedAccountDto = customerService.CreateCustomer(customerDto);
		return new ResponseEntity<>(savedAccountDto, HttpStatus.CREATED);

	}
	
	@Operation( summary = "To get data by using customer id",
			description = "To get data from the data base"
			)
	@ApiResponse( responseCode = "201",
	description = "HTPP status got result"
			)

	@GetMapping("/{id}")
	public ResponseEntity<CustomerDto> getUser(@PathVariable("id") long customerId) {
		
		CustomerDto customerDetails = customerService.getCustomer(customerId);
		return new ResponseEntity<>(customerDetails, HttpStatus.OK);
	}
	
	@Operation( summary = "To get all employee",
			description = "To get all the data from the data base"
			)
	@ApiResponse(responseCode = "201",
	         description ="to get all data from account" 
			)

	@GetMapping("/all")
	public ResponseEntity<List<CustomerDto>> getAllUsers() {
		List<CustomerDto> allCustomer = customerService.getAllCustomerDetails();
		return new ResponseEntity<>(allCustomer, HttpStatus.OK);

	}
	
	@Operation(summary  = "To delete account number",
			description = "To delete account number from the data base")
	
	@ApiResponse(responseCode = "200",
	description = "Deleted succesfully")

	@DeleteMapping("/{id}")
	public ResponseEntity<String> DeleteAccount(@PathVariable("id") long customerId) {

		boolean flag = customerService.deleteCustomer(customerId);
		if (flag) {
			return new ResponseEntity<>("Deleted succes", HttpStatus.OK);
		} else {
			return new ResponseEntity<>("Not Deleted succes", HttpStatus.OK);
		}

	}
	
	@Operation(summary = "To update Customer number",
			description = "To update the Customer number by using id in the data base")
	@ApiResponse(responseCode = "200",
	description = "TO update the Customer by using the id")

	@PutMapping("/update/{id}")
	public ResponseEntity<CustomerDto> updateCustomerDetails(@PathVariable("id") long customerId, @RequestBody CustomerDto customerDto) {

		CustomerDto updatedCustomer = customerService.updateCustomerDetails(customerId, customerDto);

		return new ResponseEntity<>(updatedCustomer, HttpStatus.OK);
	}
	

	
	
	
	
	
	

}
