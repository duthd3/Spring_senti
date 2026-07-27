package com.senti.senti_backend.member.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Senti 내부 회원 한 명을 나타내는 JPA 엔티티다.
 *
 * <p>현재 정책은 '회원 한 명 = 가입에 사용한 SNS 하나'이므로 provider와
 * providerUserId를 members 테이블에 직접 저장한다. 카카오·구글·애플이 발급한
 * Access Token은 저장하지 않는다.</p>
 */
@Entity
@Table(name = "members")
public class Member {

    // Senti 내부에서만 사용하는 회원 기본키다. SNS가 발급한 ID와 구분한다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // enum 이름(KAKAO/GOOGLE/APPLE)을 문자열로 저장해 숫자 순서 변경 문제를 피한다.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SocialProvider provider;

    /*
     * SNS가 Senti 앱에 대해 발급한 안정적인 사용자 식별자다.
     * 이메일은 제공되지 않거나 변경될 수 있으므로 로그인 식별자로 사용하지 않는다.
     */
    @Column(name = "provider_user_id", nullable = false, length = 255)
    private String providerUserId;

    // 직접 정하기 전까지 신규 가입 시 서버가 만든 임시 닉네임을 사용한다.
    @Column(nullable = false, length = 30)
    private String nickname;

    // 회원이 처음 만들어진 UTC 시각이며 가입 이력과 장애 추적에 사용한다.
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * JPA가 DB 조회 결과로 객체를 만들 때 사용하는 생성자다.
     *
     * <p>애플리케이션 코드가 불완전한 Member를 직접 만들지 못하도록
     * protected로 제한한다.</p>
     */
    protected Member() {
    }

    /**
     * @return Senti 내부 회원 ID
     */
    public Long getId() {
        return id;
    }

    /**
     * @return 이 회원이 가입할 때 사용한 SNS 제공자
     */
    public SocialProvider getProvider() {
        return provider;
    }

    /**
     * @return 해당 SNS가 발급한 사용자 식별자
     */
    public String getProviderUserId() {
        return providerUserId;
    }

    /**
     * @return 프로필에 표시할 현재 닉네임
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * @return 회원 생성 UTC 시각
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
