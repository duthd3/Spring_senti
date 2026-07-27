package com.senti.senti_backend.member.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.senti.senti_backend.member.domain.Member;
import com.senti.senti_backend.member.domain.SocialProvider;

/**
 * members 테이블의 조회와 저장을 담당하는 Spring Data JPA Repository다.
 *
 * <p>서비스는 SQL을 직접 실행하지 않고 이 인터페이스를 사용한다. Spring Data가
 * 메서드 이름과 어노테이션을 보고 실제 구현 객체를 런타임에 생성한다.</p>
 */
public interface MemberRepository extends JpaRepository<Member, Long> {

    /**
     * SNS 종류와 SNS 사용자 식별자의 조합으로 기존 회원을 찾는다.
     *
     * @param provider 카카오·구글·애플 중 하나
     * @param providerUserId 해당 제공자가 발급한 사용자 ID
     * @return 가입 이력이 있으면 Member, 없으면 빈 Optional
     */
    Optional<Member> findByProviderAndProviderUserId(
            SocialProvider provider,
            String providerUserId
    );

    /**
     * 동일 SNS 회원이 동시에 로그인해도 members 행을 하나만 생성한다.
     *
     * <p>먼저 조회한 뒤 save하는 방식은 두 요청이 동시에 들어오면 둘 다
     * '회원 없음'으로 판단할 수 있다. MySQL의 {@code INSERT IGNORE}와
     * {@code UNIQUE(provider, provider_user_id)} 제약을 함께 사용해 하나만
     * 삽입하고 나머지 요청은 기존 행을 조회하게 한다.</p>
     *
     * @param provider DB에 저장할 제공자 영문 코드
     * @param providerUserId SNS 사용자 식별자
     * @param nickname 최초 가입 시 부여할 임시 닉네임
     * @param createdAt 회원 생성 UTC 시각
     * @return 새 행이 삽입되면 1, 이미 존재하면 0
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            INSERT IGNORE INTO members (
                provider,
                provider_user_id,
                nickname,
                created_at
            )
            VALUES (:provider, :providerUserId, :nickname, :createdAt)
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("provider") String provider,
            @Param("providerUserId") String providerUserId,
            @Param("nickname") String nickname,
            @Param("createdAt") Instant createdAt
    );
}
