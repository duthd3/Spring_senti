package com.senti.senti_backend.common.config;

import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.senti.senti_backend.auth.config.JwtProperties;

/**
 * Senti API의 접근 규칙과 JWT 서명·검증 방식을 구성한다.
 *
 * <p>Spring Security가 요청마다 Authorization 헤더를 읽고 JWT를 검증한 뒤,
 * 성공한 요청의 회원 정보를 SecurityContext에 넣는다. 이후 매매 기록 API는
 * 요청 body의 userId가 아니라 이 인증 정보를 사용해야 한다.</p>
 */
@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

    // HS256은 최소 256비트(32바이트) 키를 사용해야 충분한 서명 강도를 가진다.
    private static final int MINIMUM_HMAC_KEY_BYTES = 32;

    /**
     * HTTP 요청별 인증·인가 규칙을 정의한다.
     *
     * @param http Spring Security가 제공하는 보안 설정 빌더
     * @return 모든 필터가 조립된 보안 필터 체인
     * @throws Exception Spring Security 설정 조립에 실패한 경우
     */
    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                /*
                 * 이 서버는 브라우저 쿠키 세션이 아니라 Authorization Bearer Token을
                 * 사용하는 stateless REST API다. Flutter가 소셜 SDK 토큰을 POST로
                 * 전달하므로 서버 OAuth callback과 state는 사용하지 않는다.
                 */
                .csrf(csrf -> csrf.disable())

                // 서버 메모리에 HttpSession을 만들거나 인증 상태를 보관하지 않는다.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                /*
                 * 로그인·토큰 API와 헬스체크는 인증 전에도 접근해야 한다.
                 * 그 외의 모든 API는 유효한 Senti Access Token을 요구한다.
                 */
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/actuator/health",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        )
                        .permitAll()
                        .anyRequest()
                        .authenticated())

                // Bearer JWT를 읽어 아래 jwtDecoder Bean으로 서명과 클레임을 검증한다.
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(Customizer.withDefaults()));

        return http.build();
    }

    /**
     * 환경변수의 Base64 문자열을 실제 HS256 비밀키 객체로 변환한다.
     *
     * <p>사람이 읽기 쉬운 짧은 문자열을 그대로 키로 사용하는 실수를 막기 위해
     * Base64 디코딩과 최소 길이를 시작 단계에서 검사한다.</p>
     *
     * @param properties JWT 환경설정
     * @return JWT 서명과 검증에 공통으로 사용할 비밀키
     */
    @Bean
    SecretKey jwtSecretKey(JwtProperties properties) {
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(properties.secret());
        } catch (IllegalArgumentException exception) {
            // Base64 형식이 아니면 서버를 실행하지 않아 잘못된 키 사용을 조기에 막는다.
            throw new IllegalStateException("JWT_SECRET must be Base64 encoded", exception);
        }

        if (keyBytes.length < MINIMUM_HMAC_KEY_BYTES) {
            throw new IllegalStateException("JWT_SECRET must contain at least 32 bytes");
        }

        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    /**
     * Senti Access Token을 HS256으로 서명할 인코더를 만든다.
     *
     * @param secretKey 환경변수에서 만든 비밀키
     * @return JwtTokenIssuer가 사용할 JWT 인코더
     */
    @Bean
    JwtEncoder jwtEncoder(SecretKey secretKey) {
        return NimbusJwtEncoder.withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    /**
     * 클라이언트가 보낸 Senti Access Token을 검증할 디코더를 만든다.
     *
     * <p>같은 HS256 비밀키로 서명을 확인하는 것에 더해 만료 시간, 발급자,
     * 사용 대상을 모두 검사한다. 서명만 맞고 다른 서비스용으로 발급된 토큰은
     * audience 검사에서 거부된다.</p>
     *
     * @param secretKey JWT 서명 검증용 비밀키
     * @param properties 기대하는 issuer와 audience 설정
     * @return Resource Server가 요청마다 사용할 JWT 디코더
     */
    @Bean
    JwtDecoder jwtDecoder(SecretKey secretKey, JwtProperties properties) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        // 기본 검증기는 exp, nbf 같은 시간 클레임과 issuer를 검사한다.
        OAuth2TokenValidator<Jwt> issuerValidator =
                JwtValidators.createDefaultWithIssuer(properties.issuer());

        // audience 배열에 Senti 앱 식별자가 포함되어 있는지 추가로 검사한다.
        OAuth2TokenValidator<Jwt> audienceValidator =
                new JwtClaimValidator<List<String>>(
                        "aud",
                        audience -> audience != null
                                && audience.contains(properties.audience())
                );

        // 두 검증을 모두 통과해야 인증된 사용자로 인정한다.
        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerValidator,
                        audienceValidator
                )
        );
        return decoder;
    }
}
