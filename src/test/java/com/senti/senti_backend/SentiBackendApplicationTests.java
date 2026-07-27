package com.senti.senti_backend;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.senti.senti_backend.auth.config.KakaoProperties;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "senti.auth.kakao.app-id=123456",
        "senti.auth.jwt.secret=c2VudGktdGVzdC1qd3Qtc2VjcmV0LW11c3QtYmUtYXQtbGVhc3QtMzItYnl0ZXM="
})
class SentiBackendApplicationTests {

    @Autowired
    private KakaoProperties kakaoProperties;

    @Test
    void contextLoads() {
        assertThat(kakaoProperties.appId()).isEqualTo(123456L);
    }

}
