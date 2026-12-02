# 폐기물 처리 사업자 관리 시스템

> 국세청 사업자등록 상태조회 API로 폐기물 처리 사업장의 계속 · 휴업 · 폐업 여부를 매일 검증하고, 지도 기반으로 조회 · 관리하는 웹 시스템

<!-- TODO: 사업자 검색 → 지도 마커 → 진위 확인 흐름 GIF -->

## 개요

| 항목 | 내용 |
|---|---|
| 기간 | 2024.10 ~ 2024.12 (리팩토링 2026.12) |
| 구분 | PBL(Project Based Learning) |
| 개발 담당 | 백엔드 · 프론트엔드 · 배치 전체 (원본 저장소 커밋 전부 본인) |

원본 저장소 `pbl_business_back`(백엔드) · `pbl_bussiness1`(프론트엔드)을 하나로 합쳤다. 커밋 히스토리는 그대로 유지했다.

## 기술 스택

| 구분 | 기술 |
|---|---|
| Backend | Java 17, Spring Boot 3.3, MyBatis 3, Spring Session JDBC, Spring Security Crypto (BCrypt) |
| Frontend | Vue 3, Vue Router, Axios |
| DB | PostgreSQL |
| External API | 국세청 사업자등록 상태조회(공공데이터포털), Kakao Maps, Gmail SMTP |
| Build | Gradle, Vue CLI |

## 주요 기능

- **사업장 검색**: 사업자명 · 사업자번호 · 주소 · 폐기물 처리 방법(소각 · 매립 · 재활용 · 기타) 조건 검색, 서버 페이징
- **지도 표시**: 검색 결과를 Kakao Map 마커로 표시, 영업 상태별 아이콘 구분
- **사업자 진위 확인**: 국세청 API 로 계속 · 휴업 · 폐업 여부 조회 → 상태 반영 → 호출 이력 저장
- **일일 상태 갱신**: 매일 06:00 전체 사업자를 100건 단위로 일괄 조회
- **회원 · 권한**: 가입 신청 → 관리자 승인 후 로그인, 관리자 전용 회원 관리
- **메일 발송**: 사업자 대상 메일 발송 및 발송 이력 저장

## 아키텍처

```
[Vue 3 SPA] ──/api──▶ [Spring Boot :8787]
                        ├─ Interceptor : 로그인(/api/**) · 관리자(/api/admin/**)
                        ├─ member   : 로그인 · 가입 · 승인
                        ├─ business : 검색 · 진위 확인 · 폐기물 처리 방법 등록
                        │    ├─ NtsClient ──────────▶ 국세청 상태조회 API
                        │    └─ Scheduler (06:00) ──┘
                        ├─ mail     : 메일 발송 ───────▶ Gmail SMTP
                        └─ MyBatis Mapper
                               │
                               ▼
                         [PostgreSQL]
```

```
backend/src/main/java/com/business/backend
 ├─ common     # 세션 사용자, 인터셉터, 공통 응답 · 예외 처리
 ├─ config     # MyBatis, 인터셉터 등록, 국세청 API · 스케줄, 비밀번호 인코더
 ├─ member     # 회원 (Controller · Service · Mapper · DTO)
 ├─ business   # 사업장, nts/ (국세청 API 클라이언트)
 ├─ mail       # 메일
 └─ web        # SPA 진입점
backend/src/main/resources/mapper   # 도메인별 MyBatis XML
frontend/src
 ├─ views      # 로그인 · 가입 · 메인(검색 · 지도) · 회원 관리 · 메일
 ├─ components # MapComponent (Kakao Map)
 ├─ router     # 화면 접근 제어
 └─ utils/api.js
```

## 기술적 의사결정

| 결정 | 내용 |
|---|---|
| 단일 서버 배포 | Vue 빌드 결과를 Spring Boot 정적 리소스로 출력하고, History 모드 라우팅은 `index.html` 로 fallback |
| 외부 API 서버 일원화 | 국세청 API 는 서버의 `NtsClient` 한 곳에서만 호출해 서비스 키를 클라이언트에 노출하지 않음 |
| 일괄 조회 | 국세청 API 의 1회 최대 100건 조회를 이용해 일일 갱신을 100건 단위로 묶고, 묶음 단위로 실패를 격리 |
| 외부 호출과 트랜잭션 분리 | API 호출은 트랜잭션 밖에서, 상태 반영 · 이력 저장만 트랜잭션으로 처리 |
| 외부 API 이력 적재 | 국세청 응답 원문 · 상태코드를 `api_logs` 에 저장해 조회 결과를 추적 |
| 승인 기반 가입 | 가입 즉시 사용하지 않고 관리자 승인 후 로그인 허용 |
| 서버 측 사용자 식별 | 이력 · 메일의 사용자는 요청 값이 아니라 세션 사용자로 기록 |

## 리팩토링 내역

- 두 저장소를 `backend/` · `frontend/` 로 통합, 히스토리 전체에서 비밀값(메일 계정 · 서비스 키 · 지도 키 · DB 비밀번호) 제거
- 비밀값을 환경변수 / `application-local.yml` · `.env.local` 로 분리, 미사용 의존성(JPA · H2 · MySQL · Redis 등) 정리
- 회원 · 사업장 · 메일을 도메인별 패키지로 분리하고 API 를 `/api` 아래로 정리 ([API 명세](docs/API.md))
- 국세청 API 호출을 브라우저 · Node 스케줄러에서 서버로 이전, 일일 배치를 Spring `@Scheduled` 로 통합
- 비밀번호 BCrypt 적용 (기존 SHA-256 계정은 로그인 시 자동 전환)
- 로그인 · 관리자 권한 인터셉터 추가, 화면 라우터 가드 복구
- 사업장 목록 서버 페이징, 처리 방법 필터를 서버 조회 조건으로 이동
- 진위여부 칸이 표시되지 않던 문제 · 등록되지 않은 사업장 저장 시 오류(NPE) 수정
- 매퍼 기준 DB 스키마 재정의, 단위 · 매퍼 통합 테스트와 GitHub Actions CI 추가

## 실행 방법

```bash
# 0. DB 준비 (PostgreSQL) : 스키마 + 화면 확인용 예시 데이터
psql -d <DB이름> -f backend/src/main/resources/db/schema.sql
psql -d <DB이름> -f backend/src/main/resources/db/sample-data.sql

# 1. 백엔드 설정 : 예시 파일을 복사해 값 입력 (또는 같은 이름의 환경변수 지정)
cp backend/src/main/resources/application-local.yml.example backend/src/main/resources/application-local.yml
#    DB_URL · DB_USERNAME · DB_PASSWORD · MAIL_USERNAME · MAIL_PASSWORD · NTS_SERVICE_KEY(디코딩 키)

# 2. 프론트엔드 설정 · 빌드 (결과물이 backend 정적 리소스로 출력됨)
cd frontend
cp .env.example .env.local      # VUE_APP_KAKAO_JS_KEY
npm install
npm run build

# 3. 백엔드 실행 → http://localhost:8787
cd ../backend
./gradlew bootRun
```

첫 관리자는 화면에서 '관리자'로 가입한 뒤 DB 에서 직접 승인한다 (`UPDATE users SET is_approved = TRUE WHERE user_id = '<아이디>';`). 이후 승인은 회원 관리 화면에서 한다.

프론트엔드만 고치며 볼 때는 `npm run serve`(http://localhost:8989, `/api` 는 8787 로 프록시)를 쓴다.

## 테스트

```bash
cd backend
./gradlew test                       # 단위 테스트
TEST_DB_URL=jdbc:postgresql://localhost:5432/<DB이름> ./gradlew test   # + 매퍼 통합 테스트
```

GitHub Actions 가 PR · main 푸시마다 프론트 lint · 빌드와 백엔드 빌드 · 테스트(PostgreSQL 서비스 컨테이너 포함)를 실행한다.

## 문서

- [API 명세](docs/API.md)
- [DB 스키마](backend/src/main/resources/db/schema.sql)
