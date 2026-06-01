package com.tomato.order;

import com.spring4all.swagger.EnableSwagger2Doc;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.tomato"})
@MapperScan("com.tomato.order.mapper")
@EnableFeignClients
@EnableSwagger2Doc
public class TomatoOrderApplication {

	public static void main(String[] args) {
		SpringApplication.run(TomatoOrderApplication.class, args);
	}

}
