package com.business.backend.common;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** 컨트롤러 밖(인터셉터)에서 { "message": "..." } 형식으로 오류를 응답 */
final class ErrorResponses {

    private ErrorResponses() {
    }

    static void write(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
