package com.edu.interactive;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan("com.edu.interactive.mapper")
@ComponentScan(basePackages = {"com.edu.interactive", "com.edu.common"})
public class InteractiveApplication {

    public static void main(String[] args) {
        SpringApplication.run(InteractiveApplication.class, args);
    }
}
