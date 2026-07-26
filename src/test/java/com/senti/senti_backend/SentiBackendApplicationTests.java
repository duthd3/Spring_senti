package com.senti.senti_backend;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.senti.senti_backend.auth.config.KakaoProperties;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "senti.auth.kakao.rest-api-key=test-rest-api-key",
        "senti.auth.kakao.client-secret=test-client-secret",
        "senti.auth.kakao.redirect-uri=http://localhost:8080/api/v1/auth/kakao/callback"
})
class SentiBackendApplicationTests {

    @Autowired
    private KakaoProperties kakaoProperties;

    @Test
    void contextLoads() {
        assertThat(kakaoProperties.restApiKey()).isEqualTo("test-rest-api-key");
        assertThat(kakaoProperties.clientSecret()).isEqualTo("test-client-secret");
        assertThat(kakaoProperties.redirectUri())
                .isEqualTo(URI.create("http://localhost:8080/api/v1/auth/kakao/callback"));
    }

}
