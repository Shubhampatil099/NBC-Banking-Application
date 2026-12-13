package com.tcs.bankapplication;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Spring boot open Api Documentation",
                          description = " banking Spring boot open API Documentation", 
                          version = "V.10", 
                          contact = @Contact(name = "Shubham", 
                          email = "shubhampatlhnr@gmail.com", 
                          url = "https://www.linkedin.com/in/shubham-patil-0b6a0a211/"), 
                          license = @License(name = "Apache 2.0", url = "https://www.linkedin.com/in/shubham-patil-0b6a0a211/")),
                          externalDocs = @ExternalDocumentation(description = "spring application banking"))
public class BankingApplication {

	@Bean
	public ModelMapper mapper() {
		return new ModelMapper();
	}

	public static void main(String[] args) {
		SpringApplication.run(BankingApplication.class, args);
	}

}
