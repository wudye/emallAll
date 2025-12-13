package com.mwu.autoConfig.demo;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AutoConfigApplication {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(AutoConfigApplication.class, args);
    }
}
