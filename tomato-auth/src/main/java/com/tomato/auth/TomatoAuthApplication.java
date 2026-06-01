package com.tomato.auth;

import com.spring4all.swagger.EnableSwagger2Doc;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = {"com.tomato"})
@MapperScan("com.tomato.auth.mapper")
@EnableSwagger2Doc
@EnableFeignClients
public class TomatoAuthApplication {

	public static void main(String[] args) {
		SpringApplication.run(TomatoAuthApplication.class, args);
	}

}
