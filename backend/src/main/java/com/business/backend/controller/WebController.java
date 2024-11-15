package com.business.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
public class WebController {

    @GetMapping("/")
    public String vue(){
        return "vue/index";
    }

    @GetMapping("/{path:[^\\\\.]*}")
    public String redirect() {
        return "vue/index";
    }


}