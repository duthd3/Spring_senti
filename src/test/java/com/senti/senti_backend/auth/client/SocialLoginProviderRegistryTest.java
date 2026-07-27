package com.senti.senti_backend.auth.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.senti.senti_backend.auth.exception.AuthException;
import com.senti.senti_backend.member.domain.SocialProvider;

@ExtendWith(MockitoExtension.class)
class SocialLoginProviderRegistryTest {

    @Mock
    private SocialLoginProvider kakaoLoginProvider;

    @Test
    void returnsVerifierRegisteredForProvider() {
        given(kakaoLoginProvider.provider()).willReturn(SocialProvider.KAKAO);
        SocialLoginProviderRegistry registry =
                new SocialLoginProviderRegistry(List.of(kakaoLoginProvider));

        assertThat(registry.get(SocialProvider.KAKAO))
                .isSameAs(kakaoLoginProvider);
    }

    @Test
    void rejectsProviderWithoutVerifierImplementation() {
        given(kakaoLoginProvider.provider()).willReturn(SocialProvider.KAKAO);
        SocialLoginProviderRegistry registry =
                new SocialLoginProviderRegistry(List.of(kakaoLoginProvider));

        assertThatThrownBy(() -> registry.get(SocialProvider.GOOGLE))
                .isInstanceOf(AuthException.class)
                .extracting(exception -> ((AuthException) exception).getCode())
                .isEqualTo("SOCIAL_PROVIDER_NOT_IMPLEMENTED");
    }
}
