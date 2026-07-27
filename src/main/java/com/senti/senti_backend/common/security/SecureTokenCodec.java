package com.senti.senti_backend.common.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

/**
 * 예측하기 어려운 Refresh Token을 만들고 DB 저장용 해시로 변환한다.
 *
 * <p>Refresh Token 원문은 사용자에게만 전달하고 DB에는 SHA-256 해시만
 * 저장한다. DB가 노출되더라도 저장된 값만으로 실제 토큰을 바로 사용할 수
 * 없게 하기 위한 설계다.</p>
 */
@Component
public class SecureTokenCodec {

    // 32바이트는 256비트의 무작위성을 제공하며 URL-safe Base64로 약 43자가 된다.
    private static final int TOKEN_BYTE_LENGTH = 32;

    // 보안 토큰 생성에 적합한 운영체제 난수원을 사용한다.
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * URL과 JSON에 안전하게 넣을 수 있는 무작위 토큰을 생성한다.
     *
     * @return 패딩이 없는 URL-safe Base64 토큰
     */
    public String generate() {
        byte[] bytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * 토큰 원문을 DB 조회에 사용할 고정 길이 SHA-256 해시로 바꾼다.
     *
     * @param token 사용자가 제출한 토큰 원문
     * @return 소문자 16진수 64자리 SHA-256 해시
     */
    public String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            // Java 17은 SHA-256을 반드시 제공하므로 발생한다면 실행 환경 자체의 문제다.
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
