package com.business.backend.WebVO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Data
public class WebVO {
    // 아이디(유저) 정보
    private int userSeq;
    private String userId;
    private String password;
    private String userName;
    private String email;
    private String role;
    private String isApproved;
    private boolean isApprovedBool;

    public void setIsApproved(String isApproved) {
        this.isApproved = isApproved;
        this.isApprovedBool = "t".equals(isApproved);  // Convert "t" or "f" to boolean
    }

    // 사업자 정보
    private int businessId;
    private String businessName;
    private String registrationNumber;
    private String verificationStatus;
    private String detailedAddress;
    private String processMthCd;
    private int total;

    // 이메일 내용
    private String emailReceiver;
    private String subject;
    private String body;

    // API 내용
    private String responseData;
    private String statusCode;
}
