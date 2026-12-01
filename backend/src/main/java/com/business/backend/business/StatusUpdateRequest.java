package com.business.backend.business;

import jakarta.validation.constraints.NotBlank;

/** 화면에서 조회한 국세청 상태를 반영 (서버 조회로 이전하기 전 단계) */
public record StatusUpdateRequest(
        @NotBlank String registrationNumber,
        @NotBlank String verificationStatus,
        String statusCode,
        String responseData
) {
}
