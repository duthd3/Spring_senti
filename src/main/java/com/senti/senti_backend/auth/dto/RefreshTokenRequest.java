package com.senti.senti_backend.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Access Token 갱신과 로그아웃에서 Refresh Token을 전달하는 요청이다.
 *
 * @param refreshToken 이전 로그인 또는 갱신 응답에서 받은 Refresh Token 원문
 */
public record RefreshTokenRequest(
        // 토큰이 비어 있으면 DB 조회를 시도하지 않고 400 요청 오류로 처리한다.
        @NotBlank String refreshToken
) {
}
