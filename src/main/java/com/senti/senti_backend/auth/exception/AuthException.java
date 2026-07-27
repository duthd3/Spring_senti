package com.senti.senti_backend.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * 인증 흐름에서 클라이언트에게 공개해도 되는 오류만 표현하는 예외다.
 *
 * <p>각 factory method가 HTTP 상태와 고정 오류 코드를 함께 만들기 때문에
 * Controller마다 상태 코드를 임의로 결정하지 않는다. 외부 API 원문과 비밀값은
 * message에 포함하지 않는다.</p>
 */
public class AuthException extends RuntimeException {

    /** 최종 HTTP 응답에 사용할 상태 코드다. */
    private final HttpStatus status;

    /** Flutter가 화면 분기에 사용할 안정적인 영문 오류 코드다. */
    private final String code;

    /**
     * 외부에서는 의미별 factory method만 사용하도록 생성자를 private로 제한한다.
     */
    private AuthException(
            HttpStatus status,
            String code,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.status = status;
        this.code = code;
    }

    /**
     * @return URL에 알 수 없는 provider가 들어온 400 오류
     */
    public static AuthException invalidProvider() {
        return new AuthException(
                HttpStatus.BAD_REQUEST,
                "INVALID_SOCIAL_PROVIDER",
                "지원하지 않는 소셜 로그인 제공자입니다.",
                null
        );
    }

    /**
     * @return provider enum은 있지만 로그인 Provider가 아직 없는 501 오류
     */
    public static AuthException providerNotImplemented() {
        return new AuthException(
                HttpStatus.NOT_IMPLEMENTED,
                "SOCIAL_PROVIDER_NOT_IMPLEMENTED",
                "아직 구현되지 않은 소셜 로그인 제공자입니다.",
                null
        );
    }

    /**
     * 카카오 같은 외부 제공자 통신 실패를 안전한 502 오류로 변환한다.
     *
     * @param cause 서버 로그에서 원인을 추적할 원래 예외
     * @return 외부 응답 내용을 숨긴 인증 예외
     */
    public static AuthException providerFailure(Throwable cause) {
        return new AuthException(
                HttpStatus.BAD_GATEWAY,
                "SOCIAL_PROVIDER_FAILURE",
                "소셜 로그인 제공자와 통신하지 못했습니다.",
                cause
        );
    }

    /**
     * @return 소셜 액세스 토큰이 잘못됐거나 만료됐거나 다른 앱용인 경우의 401 오류
     */
    public static AuthException invalidSocialToken() {
        return new AuthException(
                HttpStatus.UNAUTHORIZED,
                "INVALID_SOCIAL_TOKEN",
                "유효하지 않거나 만료된 소셜 로그인 토큰입니다.",
                null
        );
    }

    /**
     * @return Refresh Token이 없거나 만료·폐기된 경우의 401 오류
     */
    public static AuthException invalidRefreshToken() {
        return new AuthException(
                HttpStatus.UNAUTHORIZED,
                "INVALID_REFRESH_TOKEN",
                "유효하지 않거나 만료된 리프레시 토큰입니다.",
                null
        );
    }

    /**
     * @return 이 예외를 변환할 HTTP 상태
     */
    public HttpStatus getStatus() {
        return status;
    }

    /**
     * @return Flutter가 분기 처리할 안정적인 오류 코드
     */
    public String getCode() {
        return code;
    }
}
