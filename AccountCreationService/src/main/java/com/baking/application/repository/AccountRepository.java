package com.baking.application.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.baking.application.dto.AccountDto;
import com.baking.application.entity.Account;
import java.util.List;


public interface AccountRepository extends JpaRepository<Account, Long>{
	@Query(value = "SELECT ACCOUNT_NUMBER_SEQ.NEXTVAL FROM DUAL",
	           nativeQuery = true)
	    Long generateAccountNumber();
	
	List<Account> findByAccountNumber(long accountNumber);
	
	
}
