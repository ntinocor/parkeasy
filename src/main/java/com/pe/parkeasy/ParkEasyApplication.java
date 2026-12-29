package com.pe.parkeasy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ParkEasyApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParkEasyApplication.class, args);
    }
}
