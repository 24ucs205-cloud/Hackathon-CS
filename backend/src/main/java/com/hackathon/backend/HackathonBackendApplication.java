package com.hackathon.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HackathonBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(HackathonBackendApplication.class, args);
    }
}
