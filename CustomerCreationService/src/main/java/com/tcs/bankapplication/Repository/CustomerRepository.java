package com.tcs.bankapplication.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tcs.bankapplication.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer,Long> {
	
	Optional<Customer> findByCustomerId(Long customerId);
	

}
