package com.senti.senti_backend.auth.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.senti.senti_backend.auth.dto.RefreshTokenRequest;
import com.senti.senti_backend.auth.dto.TokenResponse;
import com.senti.senti_backend.auth.service.AuthTokenService;

/**
 * Flutter가 JSON으로 호출하는 Senti 토큰 발급·갱신·로그아웃 API다.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthTokenController {

    // 토큰의 검증, DB 잠금, 발급과 폐기는 Service에 위임한다.
    private final AuthTokenService authTokenService;

    /**
     * @param authTokenService 인증 토큰 유스케이스 Service
     */
    public AuthTokenController(AuthTokenService authTokenService) {
        this.authTokenService = authTokenService;
    }

    /**
     * Refresh Token을 회전시키면서 새 Access/Refresh Token을 발급한다.
     *
     * @param request 현재 Refresh Token
     * @return 회전된 새 토큰 쌍
     */
    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authTokenService.refresh(request.refreshToken());
    }

    /**
     * Refresh Token을 폐기해 이후 갱신을 막는다.
     *
     * @param request 폐기할 Refresh Token
     * @return 응답 body가 없는 HTTP 204
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        authTokenService.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
