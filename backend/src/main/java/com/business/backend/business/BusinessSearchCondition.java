package com.business.backend.business;

import lombok.Getter;
import lombok.Setter;

/** 사업장 검색 조건 (쿼리 파라미터 바인딩) */
@Getter
@Setter
public class BusinessSearchCondition {
    private String businessName;
    private String registrationNumber;
    private String detailedAddress;
}
