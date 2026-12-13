package com.baking.application.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;


@Entity
@Data
@Table(name = "ACCOUNT")
public class Account {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	@Column(name="ACCOUNT_HOLDER_NAME")
	private String account_holder_name;
	
	@Column(name="CUSTOMER_ID")
	private long customeId;
	
	@Column(name="BALANCE")
	private BigDecimal balance;
	
	@Column(name="ACCOUNT_NUMBER")
	private long accountNumber;
	

}
