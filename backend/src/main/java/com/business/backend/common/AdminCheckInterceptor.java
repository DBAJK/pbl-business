package com.business.backend.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/** /api/admin/** 요청의 관리자 권한을 확인한다. 로그인 확인 인터셉터 다음에 실행된다 */
public class AdminCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute(SessionUser.KEY);
        if (user instanceof SessionUser sessionUser && sessionUser.isAdmin()) {
            return true;
        }
        ErrorResponses.write(response, HttpServletResponse.SC_FORBIDDEN, "관리자만 사용할 수 있습니다.");
        return false;
    }
}
