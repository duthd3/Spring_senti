package com.senti.senti_backend.auth.client;

import com.senti.senti_backend.member.domain.SocialProvider;

/**
 * 각 SNS의 서로 다른 응답을 Senti 내부의 공통 사용자 식별 형식으로 바꾼 결과다.
 *
 * 카카오는 숫자 id, Google·Apple은 문자열 sub를 줄 수 있지만, 서비스
 * 계층에서는 모두 provider와 문자열 ID 조합으로 동일하게 처리한다.
 *
 * @param provider 사용자를 인증한 SNS 제공자
 * @param providerUserId 해당 제공자가 Senti 앱에 대해 발급한 사용자 식별자
 */
public record SocialUserIdentity(
        SocialProvider provider,
        String providerUserId
) {
}
