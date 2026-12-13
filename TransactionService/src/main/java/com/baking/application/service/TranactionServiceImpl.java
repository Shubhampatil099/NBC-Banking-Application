package com.baking.application.service;

import org.modelmapper.ModelMapper;
import org.springframework.data.repository.core.support.TransactionalRepositoryFactoryBeanSupport;
import org.springframework.stereotype.Service;

import com.baking.application.dto.TransactionDto;
import com.baking.application.repository.TransactionRepository;

import lombok.AllArgsConstructor;


@Service
public class TranactionServiceImpl implements TransactionService {
	
	private TransactionRepository transactionRepository;
	
	private ModelMapper modelMapper;

	@Override
	public TransactionDto creaditAmount(TransactionDto transactionDto) {
		//to check account id
		return transactionDto ;
	}	

}
