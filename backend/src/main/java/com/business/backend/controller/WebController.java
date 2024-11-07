package com.business.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
public class WebController {

    @GetMapping("/")
    public String vue(){
        return "vue/index";
    }

    @PostMapping("/business/getSessionInfo")
    public ResponseEntity<Map<String, Object>> getSessionInfo(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> sessionData = new HashMap<>();
        if (session != null) {
            sessionData.put("userId", session.getAttribute("userId"));
            sessionData.put("userName", session.getAttribute("userName"));
            sessionData.put("email", session.getAttribute("email"));
        }
        return ResponseEntity.ok(sessionData);
    }

}