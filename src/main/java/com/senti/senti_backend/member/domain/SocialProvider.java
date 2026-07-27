package com.senti.senti_backend.member.domain;

import java.util.Locale;

/**
 * 회원이 가입할 때 사용한 외부 인증 제공자를 나타낸다.
 *
 * <p>JSON, Java, DB에는 번역되지 않는 영문 코드를 저장한다. 화면에 보이는
 * '카카오', '구글', '애플' 같은 문구는 Flutter에서 번역한다.</p>
 */
public enum SocialProvider {
    /** 카카오 계정으로 가입한 회원이다. */
    KAKAO,

    /** 구글 계정으로 가입한 회원이다. */
    GOOGLE,

    /** 애플 계정으로 가입한 회원이다. */
    APPLE;

    /**
     * URL 경로의 {@code kakao}, {@code google}, {@code apple} 문자열을 enum으로 바꾼다.
     *
     * @param value 클라이언트가 URL에 넣은 제공자 이름
     * @return 대소문자를 정규화한 SocialProvider
     * @throws IllegalArgumentException 값이 비었거나 지원 목록에 없는 경우
     */
    public static SocialProvider from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Social provider is required");
        }

        try {
            // URL에서는 소문자를 사용해도 DB와 내부 코드는 대문자 enum으로 통일한다.
            return valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            // 원래 예외를 cause로 보존해 서버 로그에서 문제 원인을 추적할 수 있게 한다.
            throw new IllegalArgumentException("Unsupported social provider", exception);
        }
    }
}
