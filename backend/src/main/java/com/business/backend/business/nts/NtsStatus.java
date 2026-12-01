package com.business.backend.business.nts;

/**
 * 사업자 1건의 조회 결과
 *
 * @param registrationNumber 사업자등록번호 (숫자 10자리)
 * @param statusCode         납세자 상태 코드 b_stt_cd (01 계속 · 02 휴업 · 03 폐업, 국세청 미등록이면 빈 값)
 * @param rawJson            응답 원문 (호출 이력 저장용)
 */
public record NtsStatus(String registrationNumber, String statusCode, String rawJson) {

    public boolean isRegistered() {
        return statusCode != null && !statusCode.isBlank();
    }
}
