package com.senti.senti_backend.common.security;

import java.time.Instant;

/**
 * JWT 원문과 만료 시각을 함께 전달하는 내부 자료형이다.
 *
 * @param value Flutter가 Authorization 헤더에 넣을 JWT 문자열
 * @param expiresAt 해당 JWT가 더 이상 유효하지 않은 UTC 시각
 */
public record JwtAccessToken(
        String value,
        Instant expiresAt
) {
}
