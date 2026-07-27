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

/*
Swagger UI
http://localhost:8080/swagger-ui.html

OpenAPI JSON
http://localhost:8080/v3/api-docs

 */
