package com.senti.senti_backend.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import com.senti.senti_backend.TestcontainersConfiguration;
import com.senti.senti_backend.auth.dto.TokenResponse;
import com.senti.senti_backend.auth.exception.AuthException;
import com.senti.senti_backend.member.domain.SocialProvider;
import com.senti.senti_backend.member.repository.MemberRepository;
import com.senti.senti_backend.member.service.MemberService;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "senti.auth.kakao.app-id=123456",
        "senti.auth.jwt.secret=c2VudGktdGVzdC1qd3Qtc2VjcmV0LW11c3QtYmUtYXQtbGVhc3QtMzItYnl0ZXM="
})
class AuthTokenServiceIntegrationTests {

    @Autowired
    private MemberService memberService;

    @Autowired
    private AuthTokenService authTokenService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Test
    void issuesTokensAndRotatesRefreshToken() {
        String providerUserId = UUID.randomUUID().toString();
        Long memberId = memberService.findOrCreate(
                SocialProvider.KAKAO,
                providerUserId
        );

        Long existingMemberId = memberService.findOrCreate(
                SocialProvider.KAKAO,
                providerUserId
        );
        String nickname = memberRepository.findById(memberId)
                .orElseThrow()
                .getNickname();
        TokenResponse firstTokens = authTokenService.issue(memberId);

        assertThat(existingMemberId).isEqualTo(memberId);
        assertThat(nickname).matches(
                "^[가-힣]+-[23456789ABCDEFGHJKLMNPQRSTUVWXYZ]{4}$"
        );
        assertThat(memberRepository.findById(existingMemberId)
                .orElseThrow()
                .getNickname()).isEqualTo(nickname);
        assertThat(jwtDecoder.decode(firstTokens.accessToken()).getSubject())
                .isEqualTo(memberId.toString());
        assertThat(firstTokens.refreshToken()).isNotBlank();

        TokenResponse rotatedTokens = authTokenService.refresh(
                firstTokens.refreshToken()
        );

        assertThat(rotatedTokens.refreshToken())
                .isNotEqualTo(firstTokens.refreshToken());

        assertThatThrownBy(() -> authTokenService.refresh(
                firstTokens.refreshToken()
        )).isInstanceOf(AuthException.class);
    }
}
