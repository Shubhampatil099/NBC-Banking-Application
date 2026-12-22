package com.baking.application;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
	    "spring.cloud.config.enabled=false",
	    "spring.config.import=",
	    "eureka.client.enabled=false",
	    "spring.datasource.url=jdbc:oracle:thin:@//127.0.0.1:1521/XEPDB1"
	})
	class AccountCreationServiceApplicationTests {

	    @Test
	    void contextLoads() {
	    }
	}
