package com.business.backend.business;

import jakarta.validation.constraints.NotBlank;

/** 사업장의 폐기물 처리 방법 등록 */
public record WasteRegisterRequest(
        @NotBlank String businessName,
        @NotBlank String registrationNumber,
        @NotBlank String detailedAddress,
        @NotBlank String processMthCd
) {
}
