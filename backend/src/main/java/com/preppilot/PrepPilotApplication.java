package com.preppilot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PrepPilotApplication {
    public static void main(String[] args) {
        SpringApplication.run(PrepPilotApplication.class, args);
    }
}
