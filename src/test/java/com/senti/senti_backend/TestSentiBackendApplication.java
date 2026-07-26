package com.senti.senti_backend;

import org.springframework.boot.SpringApplication;

public class TestSentiBackendApplication {

    public static void main(String[] args) {
        SpringApplication.from(SentiBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
