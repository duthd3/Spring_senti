package com.senti.senti_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SentiBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(SentiBackendApplication.class, args);
    }

}
