package com.senti.senti_backend.auth.service;

import org.springframework.stereotype.Service;

import com.senti.senti_backend.auth.client.SocialLoginProvider;
import com.senti.senti_backend.auth.client.SocialLoginProviderRegistry;
import com.senti.senti_backend.auth.client.SocialUserIdentity;
import com.senti.senti_backend.auth.dto.TokenResponse;
import com.senti.senti_backend.auth.exception.AuthException;
import com.senti.senti_backend.member.domain.SocialProvider;
import com.senti.senti_backend.member.service.MemberService;

/**
 * Flutter가 받은 소셜 인증 credential을 Senti 로그인 토큰으로 교환하는
 * 흐름을 제공자와 무관하게 조율한다.
 */
@Service
public class SocialLoginService {

    private final SocialLoginProviderRegistry providerRegistry;
    private final MemberService memberService;
    private final AuthTokenService authTokenService;

    public SocialLoginService(
            SocialLoginProviderRegistry providerRegistry,
            MemberService memberService,
            AuthTokenService authTokenService
    ) {
        this.providerRegistry = providerRegistry;
        this.memberService = memberService;
        this.authTokenService = authTokenService;
    }

    /**
     * 소셜 토큰을 직접 신뢰하지 않고 제공자 서버에서 검증한다. 검증된 제공자
     * 회원번호로 회원을 찾거나 생성한 다음 Senti 자체 토큰을 발급한다.
     */
    public TokenResponse login(String providerValue, String credential) {
        SocialProvider provider = parseProvider(providerValue);
        SocialLoginProvider loginProvider = providerRegistry.get(provider);
        SocialUserIdentity identity = loginProvider.verify(credential);

        if (identity.provider() != provider) {
            throw new IllegalStateException("Social provider identity mismatch");
        }

        Long memberId = memberService.findOrCreate(
                identity.provider(),
                identity.providerUserId()
        );
        return authTokenService.issue(memberId);
    }

    private SocialProvider parseProvider(String providerValue) {
        try {
            return SocialProvider.from(providerValue);
        } catch (IllegalArgumentException exception) {
            throw AuthException.invalidProvider();
        }
    }
}
