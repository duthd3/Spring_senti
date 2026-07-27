package com.senti.senti_backend.auth.config;

import java.net.URI;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "senti.auth.kakao")
public record KakaoProperties(
        @Positive long appId,
        @NotNull URI accessTokenInfoUri
) {
}
