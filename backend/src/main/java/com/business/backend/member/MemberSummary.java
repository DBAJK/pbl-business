package com.business.backend.member;

import lombok.Getter;
import lombok.Setter;

/** 관리자 화면의 회원 목록 행 (비밀번호 제외) */
@Getter
@Setter
public class MemberSummary {
    private String userId;
    private String userName;
    private String email;
    private String role;
    private boolean approved;
}
