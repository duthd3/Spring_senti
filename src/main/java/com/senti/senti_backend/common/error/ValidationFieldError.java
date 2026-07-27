package com.senti.senti_backend.common.error;

/**
 * 요청값 검증에 실패한 필드와 공개 가능한 실패 사유다.
 *
 * @param field 잘못된 요청 필드 이름
 * @param reason 검증 실패 사유
 */
public record ValidationFieldError(
        String field,
        String reason
) {
}
