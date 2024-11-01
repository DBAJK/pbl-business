package com.business.backend.controller;

import com.business.backend.Service.WebService;
import com.business.backend.WebVO.WebVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {

    @Autowired(required=false)
    private WebService webService;

    @RequestMapping(value="/business/login", method =RequestMethod.POST)
    public int login(@RequestBody WebVO vo) {
        int LoginInfo = webService.LoginCheck(vo);

        return LoginInfo;
    }

    @RequestMapping(value="/business/getInfo", method =RequestMethod.POST)
    public List<WebVO> getBusinessInfo(@RequestBody WebVO vo) {
        return webService.selectBusinessInfo(vo);
    }

    @RequestMapping(value="/business/getUserInfo", method =RequestMethod.POST)
    public List<WebVO> getUserInfo(@RequestBody WebVO vo) {
        return webService.selectBusinessInfo(vo);
    }
}
