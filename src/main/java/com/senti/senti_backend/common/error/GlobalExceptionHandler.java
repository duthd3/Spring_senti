package com.senti.senti_backend.common.error;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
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
     * {@code @Valid} 요청 DTO의 필드 검증 실패를 HTTP 400으로 변환한다.
     *
     * <p>클라이언트가 보낸 실제 값은 응답에 포함하지 않는다. Access Token이나
     * Refresh Token 같은 민감한 값이 오류 응답과 로그에 노출되는 것을 막는다.</p>
     *
     * @param exception 요청 DTO 검증 결과를 가진 예외
     * @return 잘못된 필드와 공개 가능한 사유를 포함한 ProblemDetail
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(
            MethodArgumentNotValidException exception
    ) {
        List<ValidationFieldError> fieldErrors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::toValidationFieldError)
                .sorted(Comparator.comparing(ValidationFieldError::field))
                .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "요청값이 올바르지 않습니다."
        );
        problem.setTitle("Invalid request");
        problem.setProperty("code", "INVALID_REQUEST");
        return ResponseEntity.badRequest().body(problem);
    }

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

    private ValidationFieldError toValidationFieldError(FieldError fieldError) {
        String reason = fieldError.getDefaultMessage();
        if (reason == null || reason.isBlank()) {
            reason = "올바르지 않은 값입니다.";
        }
        return new ValidationFieldError(fieldError.getField(), reason);
    }
}
