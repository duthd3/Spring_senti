package com.senti.senti_backend.member.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

class TemporaryNicknameGeneratorTest {

    private static final Pattern TEMPORARY_NICKNAME_PATTERN = Pattern.compile(
            "^(차분한|꾸준한|신중한|담담한|침착한|성실한|꼼꼼한|솔직한|"
                    + "사려깊은|한결같은)"
                    + "(기록가|관찰자|사색가|탐구자|성찰가|원칙지킴이|"
                    + "습관지킴이)-"
                    + "[23456789ABCDEFGHJKLMNPQRSTUVWXYZ]{4}$"
    );

    @Test
    void generatesNicknameFromApprovedWordsAndReadableCode() {
        TemporaryNicknameGenerator generator =
                new TemporaryNicknameGenerator(new Random(20260727L));

        for (int count = 0; count < 100; count++) {
            assertThat(generator.generate())
                    .matches(TEMPORARY_NICKNAME_PATTERN);
        }
    }
}
