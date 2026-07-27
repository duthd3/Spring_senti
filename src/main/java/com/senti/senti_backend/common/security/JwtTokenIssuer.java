package com.senti.senti_backend.common.security;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import com.senti.senti_backend.auth.config.JwtProperties;

/**
 * 인증된 Senti 회원에게 짧게 유지되는 JWT Access Token을 발급한다.
 *
 * <p>이 클래스는 토큰을 만드는 역할만 담당한다. 토큰을 HTTP 응답에 담거나
 * Refresh Token을 DB에 저장하는 일은 {@code AuthTokenService}가 담당한다.</p>
 */
@Component
public class JwtTokenIssuer {

    // 실제 JWT 문자열을 HS256으로 서명하는 Spring Security 구성요소다.
    private final JwtEncoder jwtEncoder;

    // issuer, audience, 비밀키, 만료 시간과 같은 설정을 제공한다.
    private final JwtProperties properties;

    // 현재 시각을 직접 호출하지 않고 주입받아 테스트 가능성을 유지한다.
    private final Clock clock;

    /**
     * 필요한 의존성을 생성자로 받는다. Spring이 각 Bean을 자동 주입한다.
     *
     * @param jwtEncoder JWT를 실제 문자열로 서명하는 인코더
     * @param properties JWT 발급자, 대상, 만료 시간 설정
     * @param clock 발급·만료 시각을 계산하는 UTC Clock
     */
    public JwtTokenIssuer(
            JwtEncoder jwtEncoder,
            JwtProperties properties,
            Clock clock
    ) {
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * 회원 ID를 JWT의 subject로 담은 Access Token을 발급한다.
     *
     * @param memberId 인증이 완료된 Senti 내부 회원 ID
     * @return 서명된 JWT 원문과 만료 시각
     */
    public JwtAccessToken issue(Long memberId) {
        Instant issuedAt = Instant.now(clock);
        Instant expiresAt = issuedAt.plus(properties.accessTokenTtl());

        // 헤더에는 토큰 종류와 HS256 서명 알고리즘을 기록한다.
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        /*
         * iss와 aud는 다른 서버가 만든 토큰이 Senti에서 받아들여지는 일을 막는다.
         * sub에는 현재 회원 ID를 넣고, jti는 각 토큰을 구분하는 고유값이다.
         */
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .audience(List.of(properties.audience()))
                .subject(memberId.toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .id(UUID.randomUUID().toString())
                .claim("scope", "member")
                .build();

        // 헤더와 클레임을 비밀키로 서명해 위·변조를 검출할 수 있는 JWT로 만든다.
        String value = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
        return new JwtAccessToken(value, expiresAt);
    }
}
