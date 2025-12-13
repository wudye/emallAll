package com.mwu.mock;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@SpringBootApplication
public class MockUpstreamApplication {
    public static void main(String[] args) {
        SpringApplication.run(MockUpstreamApplication.class, args);
    }
}

