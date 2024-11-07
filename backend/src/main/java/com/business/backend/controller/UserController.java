package com.business.backend.controller;

import com.business.backend.Service.EmailService;
import com.business.backend.Service.WebService;
import com.business.backend.WebVO.WebVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {

    @Autowired(required=false)
    private WebService webService;
    @Autowired(required=false)
    private EmailService emailService;

    @RequestMapping(value="/business/login", method =RequestMethod.POST)
    public List<WebVO> login(@RequestBody WebVO vo, HttpServletRequest request) {
        HttpSession session = request.getSession();
        List<WebVO> LoginInfo = webService.LoginCheck(vo);
        if (LoginInfo != null && !LoginInfo.isEmpty()) {
            WebVO userInfo = LoginInfo.get(0);
            session.setAttribute("userId", userInfo.getUserId());  // 세션에 사용자 정보 저장
            session.setAttribute("userName", userInfo.getUserName());
            session.setAttribute("email", userInfo.getEmail());
            session.setAttribute("userRole", userInfo.getRole());
            session.setAttribute("userSeq", userInfo.getUserSeq());
        }
        return LoginInfo;
    }

    @PostMapping("/users/logout")
    public int logout(HttpServletRequest request) {
        HttpSession session = request.getSession();
        if (session != null) {
            session.invalidate();  // 세션 무효화
        }
        return 1;
    }

    @RequestMapping(value="/business/getInfo", method =RequestMethod.POST)
    public List<WebVO> getBusinessInfo(@RequestBody WebVO vo) {
        return webService.selectBusinessInfo(vo);
    }

    @RequestMapping(value="/users/getUserInfo", method =RequestMethod.POST)
    public List<WebVO> getUserInfo(@RequestBody WebVO vo) {
        return webService.getUserInfo(vo);
    }

    @RequestMapping(value= "/users/setUserInfo", method =RequestMethod.POST)
    public int setUserInfo(@RequestBody WebVO vo) {
        return webService.insertUserInfo(vo);
    }

    @RequestMapping(value= "/business/sendEmail", method =RequestMethod.POST)
    public void sendEmail(@RequestBody WebVO vo, HttpServletRequest request){
        HttpSession session = request.getSession();
        vo.setEmail(session.getAttribute("email").toString());
        vo.setUserSeq((Integer) session.getAttribute("userSeq"));
        emailService.sendMail(vo);
    }

    @RequestMapping(value= "/business/updateUser", method =RequestMethod.POST)
    public int updateUserInfo(@RequestBody WebVO vo) {
        vo.setIsApproved(vo.getIsApproved());
        return webService.updateUserInfo(vo);
    }
}
