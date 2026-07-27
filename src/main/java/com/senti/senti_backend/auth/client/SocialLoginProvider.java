package com.senti.senti_backend.auth.client;

import com.senti.senti_backend.member.domain.SocialProvider;

/**
 * Flutter에서 받은 소셜 인증 credential을 각 제공자 규칙에 따라 검증하는
 * 공통 인터페이스
 *
 * 카카오는 Access Token, Google과 Apple은 ID Token을 주로 사용한다.
 * 서비스 계층은 이 차이를 알 필요 없이 이 인터페이스만 사용하고, 토큰 종류와
 * 검증 방법은 제공자별 구현체가 담당한다.
 */
public interface SocialLoginProvider {

    /**
     * @return 이 구현체가 담당하는 소셜 로그인 제공자
     */
    SocialProvider provider();

    /**
     * 제공자 credential을 검증하고 신뢰할 수 있는 사용자 식별자를 반환한다.
     *
     * @param credential Flutter SDK가 발급받은 제공자별 인증 토큰
     * @return 제공자와 검증된 제공자 사용자 ID
     */
    SocialUserIdentity verify(String credential);
}
