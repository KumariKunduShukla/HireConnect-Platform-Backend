package com.hireconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableJpaAuditing
public class HireConnectApplication {
   public static void main(String[] args) {
	   SpringApplication.run(HireConnectApplication.class, args);
   }

}
