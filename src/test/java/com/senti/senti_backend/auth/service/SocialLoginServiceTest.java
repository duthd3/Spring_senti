package com.senti.senti_backend.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.senti.senti_backend.auth.client.SocialLoginProvider;
import com.senti.senti_backend.auth.client.SocialLoginProviderRegistry;
import com.senti.senti_backend.auth.client.SocialUserIdentity;
import com.senti.senti_backend.auth.dto.TokenResponse;
import com.senti.senti_backend.member.domain.SocialProvider;
import com.senti.senti_backend.member.service.MemberService;

@ExtendWith(MockitoExtension.class)
class SocialLoginServiceTest {

    @Mock
    private SocialLoginProviderRegistry providerRegistry;

    @Mock
    private MemberService memberService;

    @Mock
    private AuthTokenService authTokenService;

    @Mock
    private SocialLoginProvider kakaoLoginProvider;

    private SocialLoginService socialLoginService;

    @BeforeEach
    void setUp() {
        socialLoginService = new SocialLoginService(
                providerRegistry,
                memberService,
                authTokenService
        );
    }

    @Test
    void verifiesTokenFindsMemberAndIssuesSentiTokens() {
        SocialUserIdentity identity = new SocialUserIdentity(
                SocialProvider.KAKAO,
                "123456789"
        );
        TokenResponse expectedTokens = new TokenResponse(
                "access-token",
                "refresh-token"
        );
        given(providerRegistry.get(SocialProvider.KAKAO))
                .willReturn(kakaoLoginProvider);
        given(kakaoLoginProvider.verify("kakao-access-token")).willReturn(identity);
        given(memberService.findOrCreate(SocialProvider.KAKAO, "123456789"))
                .willReturn(10L);
        given(authTokenService.issue(10L)).willReturn(expectedTokens);

        TokenResponse actualTokens = socialLoginService.login(
                "kakao",
                "kakao-access-token"
        );

        assertThat(actualTokens).isEqualTo(expectedTokens);
        verify(kakaoLoginProvider).verify("kakao-access-token");
        verify(memberService).findOrCreate(SocialProvider.KAKAO, "123456789");
        verify(authTokenService).issue(10L);
    }
}
