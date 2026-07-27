package com.senti.senti_backend.member.service;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.senti.senti_backend.member.domain.Member;
import com.senti.senti_backend.member.domain.SocialProvider;
import com.senti.senti_backend.member.repository.MemberRepository;

/**
 * SNS 사용자 식별자를 Senti 회원으로 변환하는 회원 유스케이스를 담당한다.
 */
@Service
public class MemberService {

    // members 테이블 접근은 Repository를 통해서만 수행한다.
    private final MemberRepository memberRepository;

    // 가입 시간을 UTC로 기록하고 테스트에서 시간을 교체할 수 있도록 주입받는다.
    private final Clock clock;

    // 최초 가입 회원에게 Senti 분위기의 임시 닉네임을 부여한다.
    private final TemporaryNicknameGenerator nicknameGenerator;

    /**
     * 생성자 주입으로 필수 의존성을 명확히 한다.
     *
     * @param memberRepository members 테이블 접근 객체
     * @param clock 회원 생성 시각을 제공하는 UTC Clock
     * @param nicknameGenerator 신규 회원 임시 닉네임 생성기
     */
    public MemberService(
            MemberRepository memberRepository,
            Clock clock,
            TemporaryNicknameGenerator nicknameGenerator
    ) {
        this.memberRepository = memberRepository;
        this.clock = clock;
        this.nicknameGenerator = nicknameGenerator;
    }

    /**
     * 기존 SNS 회원이면 ID를 반환하고, 최초 로그인이라면 새 회원을 만든다.
     *
     * <p>이 메서드가 '로그인과 회원가입 통합' 동작의 핵심이다. 별도의 회원가입
     * API 없이 카카오 인증이 성공한 최초 시점에 members 행을 생성한다.</p>
     *
     * @param provider 인증을 완료한 SNS 제공자
     * @param providerUserId SNS가 검증해서 반환한 사용자 식별자
     * @return 기존 또는 새로 생성된 Senti 회원 ID
     */
    @Transactional
    public Long findOrCreate(SocialProvider provider, String providerUserId) {
        // DB 유니크 제약과 INSERT IGNORE로 동시 요청의 중복 가입을 방지한다.
        memberRepository.insertIfAbsent(
                provider.name(),
                providerUserId,
                nicknameGenerator.generate(),
                Instant.now(clock)
        );

        // 삽입 여부와 무관하게 최종적으로 존재하는 회원 행을 다시 읽는다.
        return memberRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .map(Member::getId)
                // INSERT 직후에도 조회되지 않는다면 DB 불변식이 깨진 서버 오류다.
                .orElseThrow(() -> new IllegalStateException("Member creation failed"));
    }
}
