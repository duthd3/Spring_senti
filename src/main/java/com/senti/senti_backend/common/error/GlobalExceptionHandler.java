package com.senti.senti_backend.common.error;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.senti.senti_backend.auth.exception.AuthException;

/**
 * Controller 밖으로 전달된 예외를 일관된 HTTP 오류 응답으로 변환한다.
 *
 * <p>내부 스택 트레이스나 카카오 응답 원문을 클라이언트에 노출하지 않고,
 * RFC 9457 계열의 {@link ProblemDetail} 형식과 안정적인 오류 코드만 반환한다.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 인증 흐름에서 예상 가능한 실패를 안전한 ProblemDetail 응답으로 만든다.
     *
     * @param exception 상태 코드와 공개 가능한 메시지를 가진 인증 예외
     * @return Flutter가 처리할 HTTP 상태, 설명, 안정적인 {@code code}
     */
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ProblemDetail> handleAuthException(AuthException exception) {
        // 예외에 미리 정의된 안전한 메시지만 detail에 넣는다.
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                exception.getStatus(),
                exception.getMessage()
        );
        problem.setTitle("Authentication failed");

        // Flutter는 번역 가능한 고정 코드를 기준으로 화면을 분기할 수 있다.
        problem.setProperty("code", exception.getCode());
        return ResponseEntity.status(exception.getStatus()).body(problem);
    }
}
