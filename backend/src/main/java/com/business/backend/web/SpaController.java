package com.business.backend.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Vue SPA 진입점. History 모드 라우팅을 위해 확장자 없는 단일 경로를 index.html 로 돌려준다.
 * API 는 /api/** 아래에 두어 이 매핑과 겹치지 않는다.
 */
@Controller
public class SpaController {

    @GetMapping("/")
    public String index() {
        return "vue/index";
    }

    @GetMapping("/{path:[^\\.]*}")
    public String forward() {
        return "vue/index";
    }
}
