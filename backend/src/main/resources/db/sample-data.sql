-- 화면 확인용 예시 데이터 (가상의 사업장 · 사업자번호. 국세청 조회 시 '미등록'으로 나온다)
INSERT INTO businesses (business_name, registration_number, verification_status, detailed_address) VALUES
    ('예시환경 주식회사', '1000000001', NULL, '서울특별시 중구 세종대로 110'),
    ('샘플자원순환',      '1000000002', NULL, '부산광역시 연제구 중앙대로 1001'),
    ('테스트소각센터',    '1000000003', NULL, '대전광역시 서구 둔산로 100')
ON CONFLICT (registration_number) DO NOTHING;

INSERT INTO business_wste (business_id, business_name, registration_number, process_mth_cd)
SELECT business_id, business_name, registration_number, '301001'
FROM businesses WHERE registration_number = '1000000003'
  AND NOT EXISTS (SELECT 1 FROM business_wste w WHERE w.registration_number = '1000000003');

-- 첫 관리자 : 화면에서 '관리자'로 가입한 뒤 아래처럼 직접 승인한다 (이후 승인은 회원 관리 화면에서)
-- UPDATE users SET is_approved = TRUE WHERE user_id = '<가입한 아이디>';
