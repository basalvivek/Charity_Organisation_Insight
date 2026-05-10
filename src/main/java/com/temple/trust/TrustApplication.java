package com.temple.trust;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TrustApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrustApplication.class, args);
    }
}
