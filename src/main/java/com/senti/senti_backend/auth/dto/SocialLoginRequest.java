package com.senti.senti_backend.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Flutter가 소셜 SDK 로그인 완료 후 백엔드에 보내는 로그인 요청이다.
 *
 * @param provider {@code KAKAO}, 향후 {@code GOOGLE}, {@code APPLE}
 * @param credential 제공자별 인증 토큰. 카카오는 Access Token을 전달한다.
 */
public record SocialLoginRequest(
        @NotBlank String provider,
        @NotBlank @Size(max = 4096) String credential
) {
}
