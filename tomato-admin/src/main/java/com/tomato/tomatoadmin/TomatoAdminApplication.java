package com.tomato.tomatoadmin;

import com.spring4all.swagger.EnableSwagger2Doc;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(scanBasePackages = {"com.tomato"})
@MapperScan("com.tomato.tomatoadmin.mapper")
@EnableFeignClients
@EnableSwagger2Doc
@EnableAsync
public class TomatoAdminApplication {

	public static void main(String[] args) {
		SpringApplication.run(TomatoAdminApplication.class, args);
	}

}
