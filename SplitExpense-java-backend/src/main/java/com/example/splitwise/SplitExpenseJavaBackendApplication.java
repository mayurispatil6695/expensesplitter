package com.example.splitwise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@EnableScheduling
@SpringBootApplication
public class SplitExpenseJavaBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(SplitExpenseJavaBackendApplication.class, args);
	}

}
