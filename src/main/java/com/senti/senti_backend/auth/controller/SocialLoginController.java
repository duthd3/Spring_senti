package com.senti.senti_backend.auth.controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.senti.senti_backend.auth.dto.SocialLoginRequest;
import com.senti.senti_backend.auth.dto.TokenResponse;
import com.senti.senti_backend.auth.service.SocialLoginService;

/**
 * Flutter SDK가 발급받은 소셜 토큰으로 Senti 로그인을 처리하는 API다.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class SocialLoginController {

    private final SocialLoginService socialLoginService;

    public SocialLoginController(SocialLoginService socialLoginService) {
        this.socialLoginService = socialLoginService;
    }

    /**
     * 제공자 서버에서 액세스 토큰을 검증한 뒤 Senti 전용 JWT와 Refresh Token을
     * 반환한다. 최초 인증이면 같은 요청 안에서 회원가입도 함께 처리한다.
     */
    @PostMapping("/social-login")
    public TokenResponse login(
            @Valid @RequestBody SocialLoginRequest request
    ) {
        return socialLoginService.login(request.provider(), request.credential());
    }
}
