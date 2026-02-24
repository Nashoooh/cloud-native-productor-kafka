package com.example.productor_kafka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ProductorKafkaApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProductorKafkaApplication.class, args);
	}

}
