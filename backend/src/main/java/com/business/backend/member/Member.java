package com.business.backend.member;

import lombok.Getter;
import lombok.Setter;

/** users 테이블 행 */
@Getter
@Setter
public class Member {
    private int userSeq;
    private String userId;
    private String password;
    private String userName;
    private String email;
    private String role;
    private boolean approved;
}
