package com.senti.senti_backend.auth.client;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.senti.senti_backend.auth.exception.AuthException;
import com.senti.senti_backend.member.domain.SocialProvider;

/**
 * 요청한 제공자에 맞는 {@link SocialLoginProvider} 구현을 찾아준다.
 *
 * Google과 Apple Provider를 나중에 추가해도 로그인 서비스와 컨트롤러는
 * 변경하지 않아도 된다.
 */
@Component
public class SocialLoginProviderRegistry {

    private final Map<SocialProvider, SocialLoginProvider> loginProviders;

    public SocialLoginProviderRegistry(
            List<SocialLoginProvider> loginProviders
    ) {
        EnumMap<SocialProvider, SocialLoginProvider> providersByType =
                new EnumMap<>(SocialProvider.class);

        for (SocialLoginProvider loginProvider : loginProviders) {
            SocialLoginProvider previous = providersByType.put(
                    loginProvider.provider(),
                    loginProvider
            );
            if (previous != null) {
                throw new IllegalStateException(
                        "Duplicate social login provider: "
                                + loginProvider.provider()
                );
            }
        }

        this.loginProviders = Map.copyOf(providersByType);
    }

    /**
     * @throws AuthException enum에는 있지만 아직 Provider가 구현되지 않은 경우
     */
    public SocialLoginProvider get(SocialProvider provider) {
        SocialLoginProvider loginProvider = loginProviders.get(provider);
        if (loginProvider == null) {
            throw AuthException.providerNotImplemented();
        }
        return loginProvider;
    }
}
