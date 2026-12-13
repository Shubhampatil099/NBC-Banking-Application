package com.tcs.bankapplication.AccountDto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
public class CustomerDto {

    private Long id;

    private String accountHolderName;
    
    private Long customerId;

    private BigDecimal balance;
}