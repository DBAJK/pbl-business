package com.business.backend.business;

import lombok.Getter;
import lombok.Setter;

/** 사업장 목록 행 (businesses + business_wste) */
@Getter
@Setter
public class Business {
    private int businessId;
    private String businessName;
    private String registrationNumber;
    private String verificationStatus;
    private String detailedAddress;
    private String processMthCd;
}
