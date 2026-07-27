package com.senti.senti_backend.auth.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.senti.senti_backend.auth.dto.TokenResponse;
import com.senti.senti_backend.auth.service.SocialLoginService;

@WebMvcTest(SocialLoginController.class)
@AutoConfigureMockMvc(addFilters = false)
class SocialLoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SocialLoginService socialLoginService;

    @Test
    void returnsSentiTokensAfterSocialLogin() throws Exception {
        given(socialLoginService.login("KAKAO", "kakao-access-token"))
                .willReturn(new TokenResponse(
                        "senti-access-token",
                        "senti-refresh-token"
                ));

        mockMvc.perform(post("/api/v1/auth/social-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "provider": "KAKAO",
                                  "credential": "kakao-access-token"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("senti-access-token"))
                .andExpect(jsonPath("$.refreshToken").value("senti-refresh-token"))
                .andExpect(jsonPath("$.tokenType").doesNotExist())
                .andExpect(jsonPath("$.expiresIn").doesNotExist());
    }

    @Test
    void rejectsBlankAccessToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/social-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "provider": "KAKAO",
                                  "credential": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("credential"));
    }
}
