package com.senti.senti_backend.auth.client.kakao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
record KakaoAccessTokenInfoResponse(
        Long id,
        @JsonProperty("app_id") Long appId,
        @JsonProperty("expires_in") Long expiresIn
) {
}
