package com.senti.senti_backend.auth.repository;

import java.time.Instant;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.senti.senti_backend.auth.domain.RefreshToken;

/**
 * Refresh Token의 저장, 회전, 로그아웃 처리를 위한 DB 접근을 담당한다.
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * 하나의 Refresh Token으로 동시에 여러 새 토큰이 발급되지 않게 행을 잠근다.
     *
     * @param tokenHash 제출된 Refresh Token 원문의 SHA-256 해시
     * @return 일치하는 RefreshToken 행
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT token FROM RefreshToken token WHERE token.tokenHash = :tokenHash")
    Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    /**
     * @param now 현재 UTC 시각
     * @return 삭제한 만료 Refresh Token 행 수
     */
    long deleteByExpiresAtBefore(Instant now);
}
