package com.business.backend.business;

/**
 * 진위 확인 결과
 *
 * @param verificationStatus 국세청 상태 코드 (01 계속 · 02 휴업 · 03 폐업, 국세청 미등록이면 빈 값)
 * @param registered         국세청에 등록된 사업자인지
 */
public record VerificationResult(String registrationNumber, String verificationStatus, boolean registered) {
}
