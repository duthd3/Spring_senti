# 소셜 로그인 API

## 로그인 흐름

1. Flutter가 사용자가 선택한 제공자의 SDK로 로그인한다.
2. Flutter가 제공자와 SDK에서 받은 인증 credential을 백엔드에 전달한다.
3. 백엔드가 provider에 맞는 `SocialLoginProvider` 구현체를 선택한다.
4. 선택된 Provider가 제공자 규칙에 따라 토큰 서명, 만료, 앱 대상 등을 확인한다.
5. 검증된 `provider + provider_user_id` 회원이 없으면 생성하고, 있으면 기존
   회원을 사용한다.
6. 백엔드가 Senti Access Token과 Refresh Token을 발급한다.

제공자 credential은 검증에만 사용하며 DB에 저장하지 않는다. 세 제공자가
공통 Controller, Service, 회원 처리, JWT 발급 흐름을 사용하고
`KakaoLoginProvider`, `GoogleLoginProvider`, `AppleLoginProvider`만
제공자별로 분리된다.

| provider | Flutter가 `credential`에 전달할 값 | 백엔드 검증 방식 |
| --- | --- | --- |
| `KAKAO` | Kakao Access Token | 카카오 토큰 정보 API 호출 및 앱 ID 확인 |
| `GOOGLE` | Google ID Token | Google 서명·issuer·audience·만료 검증 |
| `APPLE` | Apple Identity Token | Apple 서명·issuer·audience·만료·nonce 검증 |

현재 실제 검증 구현은 `KAKAO`만 완료되어 있다. `GOOGLE`, `APPLE` 요청은
HTTP 501과 `SOCIAL_PROVIDER_NOT_IMPLEMENTED`를 반환하며, 이후 각 Provider만
추가하면 공통 로그인 흐름에 자동으로 연결된다.

## 소셜 로그인

```http
POST /api/v1/auth/social-login
Content-Type: application/json

{
  "provider": "KAKAO",
  "credential": "kakao-access-token"
}
```

성공 응답:

```json
{
  "accessToken": "senti-jwt",
  "refreshToken": "opaque-refresh-token"
}
```

카카오 토큰이 만료됐거나 다른 카카오 앱에서 발급된 토큰이면 HTTP 401과
`INVALID_SOCIAL_TOKEN`을 반환한다. 카카오 서버와 통신할 수 없으면 HTTP 502와
`SOCIAL_PROVIDER_FAILURE`를 반환한다.

## Access Token 사용

```http
Authorization: Bearer {accessToken}
```

Senti Access Token은 기본 15분 동안 유효하다. 백엔드는 서명, 발급자, 대상,
만료 시간을 검증하고 JWT의 `sub`를 현재 `memberId`로 사용한다.

## 토큰 갱신

```http
POST /api/v1/auth/refresh
Content-Type: application/json

{
  "refreshToken": "opaque-refresh-token"
}
```

응답 형식은 소셜 로그인과 같다. 갱신에 사용한 Refresh Token은 즉시 폐기되고
새 Refresh Token으로 교체된다.

## 로그아웃

```http
POST /api/v1/auth/logout
Content-Type: application/json

{
  "refreshToken": "opaque-refresh-token"
}
```

응답:

```http
HTTP/1.1 204 No Content
```

## 환경변수

```properties
KAKAO_APP_ID=카카오_개발자센터의_숫자형_앱_ID
JWT_SECRET=base64-encoded-secret
```

`KAKAO_APP_ID`는 REST API 키나 Native App Key가 아니라 카카오 개발자센터
앱 설정에 표시되는 숫자형 앱 ID다.

개발용 JWT Secret은 다음 명령으로 생성할 수 있다.

```bash
openssl rand -base64 32
```

실제 비밀값은 `.env` 또는 배포 환경의 Secret Manager에만 저장한다.
