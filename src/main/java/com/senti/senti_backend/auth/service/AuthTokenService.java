package com.senti.senti_backend.auth.service;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.senti.senti_backend.auth.config.AuthTokenProperties;
import com.senti.senti_backend.auth.domain.RefreshToken;
import com.senti.senti_backend.auth.dto.TokenResponse;
import com.senti.senti_backend.auth.exception.AuthException;
import com.senti.senti_backend.auth.repository.RefreshTokenRepository;
import com.senti.senti_backend.common.security.JwtAccessToken;
import com.senti.senti_backend.common.security.JwtTokenIssuer;
import com.senti.senti_backend.common.security.SecureTokenCodec;

/**
 * 회원에게 Senti Access/Refresh Token을 발급하고 Refresh Token을 관리한다.
 */
@Service
public class AuthTokenService {

    // Refresh Token 해시의 저장, 잠금 조회, 폐기를 담당한다.
    private final RefreshTokenRepository refreshTokenRepository;

    // 원문 Refresh Token 생성과 해시 변환을 담당한다.
    private final SecureTokenCodec tokenCodec;

    // 회원 ID를 subject로 가진 Senti JWT Access Token을 발급한다.
    private final JwtTokenIssuer jwtTokenIssuer;

    // Refresh Token 만료 시간을 제공한다.
    private final AuthTokenProperties properties;

    // 만료와 발급 시각을 UTC로 계산한다.
    private final Clock clock;

    /**
     * 생성자 주입으로 토큰 처리에 필요한 모든 의존성을 받는다.
     *
     * @param refreshTokenRepository Refresh Token 저장소
     * @param tokenCodec 불투명 토큰 생성 및 해시 도구
     * @param jwtTokenIssuer Access Token 발급기
     * @param properties Refresh Token 만료 시간 설정
     * @param clock 현재 UTC 시각 제공자
     */
    public AuthTokenService(
            RefreshTokenRepository refreshTokenRepository,
            SecureTokenCodec tokenCodec,
            JwtTokenIssuer jwtTokenIssuer,
            AuthTokenProperties properties,
            Clock clock
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenCodec = tokenCodec;
        this.jwtTokenIssuer = jwtTokenIssuer;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * 소셜 인증을 마친 회원에게 Senti Access/Refresh Token을 발급한다.
     *
     * <p>이 메서드의 memberId는 Controller 요청에서 직접 받지 않고, 반드시
     * 제공자 토큰 검증과 회원 조회를 마친 SocialLoginService가 전달한다.</p>
     */
    @Transactional
    public TokenResponse issue(Long memberId) {
        return issueTokenPair(memberId, Instant.now(clock));
    }

    /**
     * 유효한 Refresh Token을 새 Access/Refresh Token 쌍으로 회전한다.
     *
     * @param rawRefreshToken 클라이언트가 보관하던 Refresh Token 원문
     * @return 새 토큰 쌍
     * @throws AuthException 토큰이 없거나 만료·폐기된 경우
     */
    @Transactional
    public TokenResponse refresh(String rawRefreshToken) {
        Instant now = Instant.now(clock);

        // 동시 갱신 요청이 둘 다 성공하지 않도록 해당 토큰 행을 잠근다.
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenCodec.hash(rawRefreshToken))
                .orElseThrow(AuthException::invalidRefreshToken);

        if (!refreshToken.isUsableAt(now)) {
            throw AuthException.invalidRefreshToken();
        }

        // 기존 토큰을 먼저 폐기하고 같은 트랜잭션 안에서 새로운 토큰을 만든다.
        refreshToken.revoke(now);
        return issueTokenPair(refreshToken.getMemberId(), now);
    }

    /**
     * 로그아웃 시 전달된 Refresh Token을 폐기한다.
     *
     * <p>토큰이 없어도 동일하게 성공 처리해 특정 토큰의 존재 여부를 외부에
     * 노출하지 않는다. 이미 발급된 Access Token은 최대 15분 후 자연 만료된다.</p>
     *
     * @param rawRefreshToken 폐기할 Refresh Token 원문
     */
    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenRepository
                .findByTokenHashForUpdate(tokenCodec.hash(rawRefreshToken))
                .ifPresent(token -> token.revoke(Instant.now(clock)));
    }

    /**
     * 회원 한 명에게 Access Token과 새 Refresh Token을 함께 발급한다.
     *
     * @param memberId 토큰 주체가 될 Senti 회원 ID
     * @param now 발급 기준 UTC 시각
     * @return Flutter에 반환할 토큰 응답
     */
    private TokenResponse issueTokenPair(Long memberId, Instant now) {
        // 토큰 발급 기회에 이미 만료된 Refresh Token 행을 정리한다.
        refreshTokenRepository.deleteByExpiresAtBefore(now);

        // Access Token은 서명된 JWT라 DB에 저장하지 않고 자체 검증한다.
        JwtAccessToken accessToken = jwtTokenIssuer.issue(memberId);

        // Refresh Token은 예측 불가능한 원문을 만들고 DB에는 해시만 저장한다.
        String rawRefreshToken = tokenCodec.generate();
        refreshTokenRepository.save(
                RefreshToken.issue(
                        memberId,
                        tokenCodec.hash(rawRefreshToken),
                        now.plus(properties.refreshTokenTtl()),
                        now
                )
        );

        return new TokenResponse(
                accessToken.value(),
                rawRefreshToken
        );
    }
}
