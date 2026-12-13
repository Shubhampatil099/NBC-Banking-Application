package com.baking.application;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication

public class AccountCreationServiceApplication {
	
	@Bean
	public ModelMapper modelMapper() {
		return new ModelMapper();
		
	}
	
	
	@Bean
	@LoadBalanced
	public WebClient.Builder webClienBuilder() {
		
		return WebClient.builder();
		
	}
	public static void main(String[] args) {
		SpringApplication.run(AccountCreationServiceApplication.class, args);
	}

}
