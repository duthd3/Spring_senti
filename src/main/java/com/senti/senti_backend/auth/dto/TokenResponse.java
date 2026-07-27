package com.senti.senti_backend.auth.dto;

/**
 * 소셜 로그인 또는 토큰 갱신 성공 시 Flutter에 반환하는 인증 토큰 응답이다.
 *
 * @param accessToken API의 Authorization 헤더에 사용할 짧은 수명의 Senti JWT
 * @param refreshToken Access Token을 갱신할 때 사용할 긴 수명의 불투명 토큰
 */
public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
