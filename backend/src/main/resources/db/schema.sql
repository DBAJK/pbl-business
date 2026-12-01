-- 폐기물 처리 사업자 관리 시스템 스키마 (PostgreSQL)
-- 원본 DB 가 남아 있지 않아, 애플리케이션 매퍼(resources/mapper/*.xml)가 쓰는 테이블 · 컬럼을 기준으로 작성했다.
-- 세션 테이블(spring_session*)은 spring.session.jdbc.initialize-schema 로 자동 생성된다.

-- 회원 : 가입 후 관리자 승인(is_approved) 이 있어야 로그인할 수 있다
CREATE TABLE IF NOT EXISTS users (
    user_seq     SERIAL       PRIMARY KEY,
    user_id      VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(100) NOT NULL,              -- BCrypt 해시 (60자)
    username     VARCHAR(50)  NOT NULL,
    email        VARCHAR(100) NOT NULL,
    role         VARCHAR(20)  NOT NULL,              -- '관리자' | '사용자'
    is_approved  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 사업장 : verification_status 는 국세청 납세자 상태 코드 (01 계속 · 02 휴업 · 03 폐업)
CREATE TABLE IF NOT EXISTS businesses (
    business_id          SERIAL       PRIMARY KEY,
    business_name        VARCHAR(200) NOT NULL,
    registration_number  VARCHAR(20)  NOT NULL UNIQUE,
    verification_status  VARCHAR(2),
    detailed_address     VARCHAR(300) NOT NULL,
    created_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP
);

-- 사업장별 폐기물 처리 방법 (301001 소각 · 301002 매립 · 301003 재활용 · 301004 기타)
CREATE TABLE IF NOT EXISTS business_wste (
    wste_seq             SERIAL       PRIMARY KEY,
    business_id          INTEGER      NOT NULL REFERENCES businesses (business_id),
    business_name        VARCHAR(200) NOT NULL,
    registration_number  VARCHAR(20)  NOT NULL,
    process_mth_cd       VARCHAR(6)   NOT NULL,
    created_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_business_wste_business ON business_wste (business_id);

-- 메일 발송 이력 : email_id 는 받는 사람 주소
CREATE TABLE IF NOT EXISTS emails (
    email_seq  SERIAL       PRIMARY KEY,
    email_id   VARCHAR(100) NOT NULL,
    user_seq   INTEGER      REFERENCES users (user_seq),
    subject    VARCHAR(200) NOT NULL,
    body       TEXT         NOT NULL,
    sent_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 국세청 API 호출 이력 : 일일 배치 실행분은 user_seq 가 비어 있다
CREATE TABLE IF NOT EXISTS api_logs (
    api_seq        SERIAL      PRIMARY KEY,
    user_seq       INTEGER     REFERENCES users (user_seq),
    request_body   TEXT,
    response_body  TEXT,
    status_code    VARCHAR(10),
    created_at     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);
