package com.business.backend.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/** /api/** 요청의 로그인 여부를 확인한다. 로그인하지 않았으면 401 */
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionUser.KEY) instanceof SessionUser) {
            return true;
        }
        ErrorResponses.write(response, HttpServletResponse.SC_UNAUTHORIZED, "로그인이 필요합니다.");
        return false;
    }
}
