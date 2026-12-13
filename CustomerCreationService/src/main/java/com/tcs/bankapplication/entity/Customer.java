package com.tcs.bankapplication.entity;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "BANK_ACCOUNT")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Account details ")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "ACCOUNT_ID")
    private Long id;
    
    @Schema( description = "Account holder name can't be empty"
    		)
    @Column(name = "ACCOUNT_HOLDER_NAME", nullable = false)
    private String accountHolderName;
    
    @Column(name = "CUSTOMER_ID", nullable = false ,unique = true)
    private Long customerId;
    
    @Schema(description = "User balance can't be null "
    		)  
    @Column(name = "BALANCE", nullable = false)
    
    private BigDecimal balance;
    
    
}