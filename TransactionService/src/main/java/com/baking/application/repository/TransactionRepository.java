package com.baking.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.baking.application.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

}
