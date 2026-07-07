package com.nutrimind.nutrimind_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.nutrimind")
@EnableJpaRepositories(basePackages = "com.nutrimind.repository")
@EntityScan(basePackages = "com.nutrimind.entity")
public class NutrimindBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(NutrimindBackendApplication.class, args);
	}

}
