package com.tomato.common;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.tomato"})
public class TomatoCommonApplication {

	public static void main(String[] args) {
		SpringApplication.run(TomatoCommonApplication.class, args);
	}

}
