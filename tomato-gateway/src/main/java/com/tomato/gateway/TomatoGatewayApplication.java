package com.tomato.gateway;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = {"com.tomato"})
@EnableDiscoveryClient
@MapperScan("com.tomato.gateway.mapper")
public class TomatoGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(TomatoGatewayApplication.class, args);
	}

}
