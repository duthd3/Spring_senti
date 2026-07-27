package com.senti.senti_backend.auth.config;

import java.time.Duration;

import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "senti.auth.token")
public record AuthTokenProperties(
        @NotNull Duration refreshTokenTtl
) {
}
