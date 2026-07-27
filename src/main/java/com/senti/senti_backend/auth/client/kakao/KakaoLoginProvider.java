package com.senti.senti_backend.auth.client.kakao;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.senti.senti_backend.auth.client.SocialLoginProvider;
import com.senti.senti_backend.auth.client.SocialUserIdentity;
import com.senti.senti_backend.auth.config.KakaoProperties;
import com.senti.senti_backend.auth.exception.AuthException;
import com.senti.senti_backend.member.domain.SocialProvider;

/**
 * Flutter Kakao SDK가 발급한 액세스 토큰을 카카오 서버에서 검증한다.
 *
 * Flutter가 보내는 회원번호나 프로필은 신뢰하지 않는다. 백엔드가 카카오의
 * 액세스 토큰 정보 조회 API를 직접 호출하고, 응답의 앱 ID와 회원번호를
 * 확인한 뒤에만 Senti 회원으로 인정한다.
 */
@Component
public class KakaoLoginProvider implements SocialLoginProvider {

    private final RestClient restClient;
    private final KakaoProperties properties;

    public KakaoLoginProvider(
            RestClient restClient,
            KakaoProperties properties
    ) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public SocialProvider provider() {
        return SocialProvider.KAKAO;
    }

    /**
     * 카카오가 토큰을 유효하다고 응답하고, 토큰을 발급한 앱이 Senti와 일치하는지
     * 확인한다. 다른 카카오 앱에서 발급된 정상 토큰은 로그인에 사용할 수 없다.
     */
    @Override
    public SocialUserIdentity verify(String credential) {
        try {
            KakaoAccessTokenInfoResponse tokenInfo = restClient.get()
                    .uri(properties.accessTokenInfoUri())
                    .headers(headers -> headers.setBearerAuth(credential))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(KakaoAccessTokenInfoResponse.class);

            validate(tokenInfo);
            return new SocialUserIdentity(
                    SocialProvider.KAKAO,
                    tokenInfo.id().toString()
            );
        } catch (AuthException exception) {
            throw exception;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().is4xxClientError()) {
                throw AuthException.invalidSocialToken();
            }
            throw AuthException.providerFailure(exception);
        } catch (RestClientException exception) {
            throw AuthException.providerFailure(exception);
        }
    }

    private void validate(KakaoAccessTokenInfoResponse tokenInfo) {
        if (tokenInfo == null
                || tokenInfo.id() == null
                || tokenInfo.id() <= 0
                || tokenInfo.appId() == null
                || tokenInfo.expiresIn() == null
                || tokenInfo.expiresIn() <= 0
                || tokenInfo.appId() != properties.appId()) {
            throw AuthException.invalidSocialToken();
        }
    }
}
