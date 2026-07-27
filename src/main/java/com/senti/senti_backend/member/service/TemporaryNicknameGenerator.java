package com.senti.senti_backend.member.service;

import java.security.SecureRandom;
import java.util.random.RandomGenerator;

import org.springframework.stereotype.Component;

/**
 * 신규 회원이 직접 닉네임을 정하기 전까지 사용할 임시 닉네임을 생성한다.
 */
@Component
public class TemporaryNicknameGenerator {

    private static final String[] ADJECTIVES = {
            "차분한",
            "꾸준한",
            "신중한",
            "담담한",
            "침착한",
            "성실한",
            "꼼꼼한",
            "솔직한",
            "사려깊은",
            "한결같은"
    };

    private static final String[] NOUNS = {
            "기록가",
            "관찰자",
            "사색가",
            "탐구자",
            "성찰가",
            "원칙지킴이",
            "습관지킴이"
    };

    private static final String CODE_CHARACTERS =
            "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final int CODE_LENGTH = 4;

    private final RandomGenerator random;

    public TemporaryNicknameGenerator() {
        this(new SecureRandom());
    }

    TemporaryNicknameGenerator(RandomGenerator random) {
        this.random = random;
    }

    /**
     * @return {@code 차분한기록가-7K2M} 형식의 임시 닉네임
     */
    public String generate() {
        String adjective = randomElement(ADJECTIVES);
        String noun = randomElement(NOUNS);
        StringBuilder nickname = new StringBuilder(adjective)
                .append(noun)
                .append('-');

        for (int index = 0; index < CODE_LENGTH; index++) {
            nickname.append(CODE_CHARACTERS.charAt(
                    random.nextInt(CODE_CHARACTERS.length())
            ));
        }
        return nickname.toString();
    }

    private String randomElement(String[] values) {
        return values[random.nextInt(values.length)];
    }
}
