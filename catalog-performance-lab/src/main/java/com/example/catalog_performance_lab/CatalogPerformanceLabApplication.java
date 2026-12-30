package com.example.catalog_performance_lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableCaching
public class CatalogPerformanceLabApplication {

	public static void main(String[] args) {
		SpringApplication.run(CatalogPerformanceLabApplication.class, args);
	}

}
