package com.business.backend.common;

import java.io.Serializable;

/**
 * 세션에 보관하는 로그인 사용자. JDBC 세션 저장소에 직렬화되므로 Serializable.
 * 사용자 식별이 필요한 처리는 요청 값이 아니라 이 객체를 기준으로 한다.
 */
public record SessionUser(int userSeq, String userId, String userName, String role) implements Serializable {

    public static final String KEY = "LOGIN_USER";
    public static final String ADMIN_ROLE = "관리자";

    public boolean isAdmin() {
        return ADMIN_ROLE.equals(role);
    }
}
