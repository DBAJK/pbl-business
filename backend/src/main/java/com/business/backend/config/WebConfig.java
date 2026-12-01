package com.business.backend.config;

import com.business.backend.common.AdminCheckInterceptor;
import com.business.backend.common.LoginCheckInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * API 접근 제어
 * - /api/**        : 로그인 필요 (로그인 · 가입 · 로그아웃 · 세션 조회 제외)
 * - /api/admin/**  : 관리자 권한 필요
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginCheckInterceptor())
                .order(1)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/members/login",
                        "/api/members/signup",
                        "/api/members/logout",
                        "/api/members/me");

        registry.addInterceptor(new AdminCheckInterceptor())
                .order(2)
                .addPathPatterns("/api/admin/**");
    }
}
