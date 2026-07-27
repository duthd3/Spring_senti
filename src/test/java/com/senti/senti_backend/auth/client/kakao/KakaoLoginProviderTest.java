package com.senti.senti_backend.auth.client.kakao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.senti.senti_backend.auth.client.SocialUserIdentity;
import com.senti.senti_backend.auth.config.KakaoProperties;
import com.senti.senti_backend.auth.exception.AuthException;
import com.senti.senti_backend.member.domain.SocialProvider;

class KakaoLoginProviderTest {

    private static final long APP_ID = 123456L;
    private static final URI TOKEN_INFO_URI =
            URI.create("https://kapi.kakao.com/v1/user/access_token_info");

    private MockRestServiceServer server;
    private KakaoLoginProvider loginProvider;

    @BeforeEach
    void setUp() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        server = MockRestServiceServer.bindTo(restClientBuilder).build();
        loginProvider = new KakaoLoginProvider(
                restClientBuilder.build(),
                new KakaoProperties(APP_ID, TOKEN_INFO_URI)
        );
    }

    @Test
    void verifiesAccessTokenAndReturnsKakaoIdentity() {
        server.expect(requestTo(TOKEN_INFO_URI))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer kakao-access-token"
                ))
                .andRespond(withSuccess(
                        """
                                {
                                  "id": 123456789,
                                  "app_id": 123456,
                                  "expires_in": 7199
                                }
                                """,
                        MediaType.APPLICATION_JSON
                ));

        SocialUserIdentity identity = loginProvider.verify("kakao-access-token");

        assertThat(identity.provider()).isEqualTo(SocialProvider.KAKAO);
        assertThat(identity.providerUserId()).isEqualTo("123456789");
        server.verify();
    }

    @Test
    void rejectsTokenIssuedForDifferentKakaoApp() {
        server.expect(requestTo(TOKEN_INFO_URI))
                .andRespond(withSuccess(
                        """
                                {
                                  "id": 123456789,
                                  "app_id": 999999,
                                  "expires_in": 7199
                                }
                                """,
                        MediaType.APPLICATION_JSON
                ));

        assertThatThrownBy(() -> loginProvider.verify("other-app-token"))
                .isInstanceOf(AuthException.class)
                .extracting(exception -> ((AuthException) exception).getCode())
                .isEqualTo("INVALID_SOCIAL_TOKEN");
        server.verify();
    }
}
