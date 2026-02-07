package com.example.web_backend.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example.web_backend")
public class WebBaseBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebBaseBackendApplication.class, args);
	}

}
