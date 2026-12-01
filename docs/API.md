# API 명세

- 모든 API 는 `/api` 아래에 있고, 세션 쿠키로 인증한다.
- 오류 응답 본문은 `{ "message": "..." }` 형식이다.
- 접근 제어 : `/api/**` 는 로그인 필요 (로그인 · 가입 · 로그아웃 · 세션 조회 제외), `/api/admin/**` 는 관리자만

## 엔드포인트

### 회원

| 메서드 | 경로 | 설명 | 응답 |
|---|---|---|---|
| POST | `/api/members/login` | 로그인 `{ userId, password }` | 200 세션 사용자 · 401 불일치 · 403 승인 대기 |
| POST | `/api/members/logout` | 로그아웃 | 204 |
| GET | `/api/members/me` | 현재 세션 사용자 | 200 `{ userSeq, userId, userName, role, admin }` · 401 |
| POST | `/api/members/signup` | 가입 신청 `{ userId, password, userName, email, role }` | 201 · 400 입력 오류 · 409 아이디 중복 |
| GET | `/api/admin/members` | 회원 목록 (관리자) | 200 |
| PATCH | `/api/admin/members/{userId}/approval` | 승인 상태 변경 `{ approved }` (관리자) | 204 · 404 |

### 사업장

| 메서드 | 경로 | 설명 | 응답 |
|---|---|---|---|
| GET | `/api/businesses` | 검색 `businessName · registrationNumber · detailedAddress · processMthCd · page · size(최대 100)` | 200 `{ items, total, page, size }` |
| POST | `/api/businesses/{registrationNumber}/verify` | 국세청 상태조회 후 반영 | 200 `{ registrationNumber, verificationStatus, registered }` · 502 국세청 API 오류 |
| POST | `/api/businesses/waste` | 폐기물 처리 방법 등록 `{ businessName, registrationNumber, detailedAddress, processMthCd }` | 201 · 404 등록되지 않은 사업장 |

### 메일

| 메서드 | 경로 | 설명 | 응답 |
|---|---|---|---|
| POST | `/api/mail` | 메일 발송 `{ emailReceiver, subject, body }`, 보낸 사람은 세션 사용자 | 204 |

## 코드

| 구분 | 코드 |
|---|---|
| 진위 상태 `verificationStatus` | `01` 계속사업자 · `02` 휴업자 · `03` 폐업자 (국세청 b_stt_cd) |
| 처리 방법 `processMthCd` | `301001` 소각 · `301002` 매립 · `301003` 재활용 · `301004` 기타 |

## 변경 이력 (리팩토링 전 → 후)

| 기능 | 이전 | 현재 |
|---|---|---|
| 로그인 | `POST /business/login` | `POST /api/members/login` |
| 세션 조회 | `/business/getSessionInfo` | `GET /api/members/me` |
| 로그아웃 | `POST /users/logout` | `POST /api/members/logout` |
| 가입 | `POST /users/setUserInfo` | `POST /api/members/signup` |
| 회원 목록 | `POST /users/getUserInfo` | `GET /api/admin/members` |
| 승인 변경 | `POST /business/updateUser` | `PATCH /api/admin/members/{userId}/approval` |
| 사업장 검색 | `POST /business/getInfo` (전체 반환) | `GET /api/businesses` (서버 페이징) |
| 진위 확인 | 브라우저가 국세청 API 직접 호출 → `POST /business/bSttCdUp` | `POST /api/businesses/{registrationNumber}/verify` |
| 일괄 갱신 | Node 스케줄러 → `GET /business/getRegistNum` · `POST /business/bSttCdUp` | 서버 내부 `@Scheduled` (API 없음) |
| 폐기물 등록 | `POST /business/insertBusinessWste` | `POST /api/businesses/waste` |
| 메일 발송 | `POST /business/sendEmail` (userSeq 를 요청으로 받음) | `POST /api/mail` (세션 사용자) |
