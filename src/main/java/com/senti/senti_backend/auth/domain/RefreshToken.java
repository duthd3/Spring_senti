package com.senti.senti_backend.auth.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Access Token을 새로 발급받을 수 있는 Refresh Token의 서버 저장 정보다.
 *
 * <p>클라이언트가 가진 원문은 저장하지 않고 tokenHash만 저장한다. 갱신할 때
 * 기존 행을 revoked 상태로 바꾸고 새 토큰을 발급하는 rotation 방식을 사용해
 * 동일 Refresh Token의 반복 사용을 막는다.</p>
 */
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    // Refresh Token 행 자체를 구분하는 DB 자동 증가 기본키다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 이 토큰으로 Access Token을 발급받을 수 있는 Senti 회원 ID다.
    @Column(name = "member_id", nullable = false)
    private Long memberId;

    // 클라이언트가 가진 원문 Refresh Token의 SHA-256 해시다.
    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    // 아직 폐기되지 않았더라도 이 시각 이후에는 사용할 수 없다.
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    // null이면 활성 상태이고, 값이 있으면 해당 시각에 로그아웃 또는 회전으로 폐기됐다.
    @Column(name = "revoked_at")
    private Instant revokedAt;

    // Refresh Token이 처음 발급된 UTC 시각이다.
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * JPA 전용 기본 생성자다.
     */
    protected RefreshToken() {
    }

    /**
     * factory method만 완전한 RefreshToken을 만들도록 제한한 내부 생성자다.
     */
    private RefreshToken(
            Long memberId,
            String tokenHash,
            Instant expiresAt,
            Instant createdAt
    ) {
        this.memberId = memberId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    /**
     * 새로운 Refresh Token 저장 정보를 만든다.
     *
     * @param memberId 토큰 소유 회원 ID
     * @param tokenHash 원문 토큰의 SHA-256 해시
     * @param expiresAt 만료 UTC 시각
     * @param createdAt 생성 UTC 시각
     * @return 아직 폐기되지 않은 RefreshToken
     */
    public static RefreshToken issue(
            Long memberId,
            String tokenHash,
            Instant expiresAt,
            Instant createdAt
    ) {
        return new RefreshToken(memberId, tokenHash, expiresAt, createdAt);
    }

    /**
     * @param now 현재 UTC 시각
     * @return 폐기되지 않았고 아직 만료 전이면 true
     */
    public boolean isUsableAt(Instant now) {
        return revokedAt == null && expiresAt.isAfter(now);
    }

    /**
     * Refresh Token을 더 이상 사용할 수 없도록 폐기 시각을 기록한다.
     *
     * @param now 폐기한 UTC 시각
     */
    public void revoke(Instant now) {
        // 이미 폐기된 토큰의 최초 폐기 시각은 덮어쓰지 않는다.
        if (revokedAt == null) {
            revokedAt = now;
        }
    }

    /**
     * @return 이 Refresh Token의 소유 회원 ID
     */
    public Long getMemberId() {
        return memberId;
    }
}
