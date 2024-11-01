package com.business.backend.WebVO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class WebVO {
    // 아이디 정보
    private String userName;
    private String password;

    // 사업자 정보
    private String businessId;
    private String businessName;
    private String registrationNumber;
    private String verificationStatus;
    private String detailedAddress;
}
