package com.business.backend.controller;

import com.business.backend.Service.EmailService;
import com.business.backend.Service.WebService;
import com.business.backend.WebVO.WebVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.thymeleaf.web.IWebApplication;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class UserController {

    @Autowired(required=false)
    private WebService webService;
    @Autowired(required=false)
    private EmailService emailService;

    @RequestMapping(value="/business/login", method =RequestMethod.POST)
    public ResponseEntity<String> login(@RequestBody WebVO vo, HttpServletRequest request) {
        HttpSession session = request.getSession();
        List<WebVO> LoginInfo = webService.LoginCheck(vo);
        if (LoginInfo != null && !LoginInfo.isEmpty()) {
            WebVO userInfo = LoginInfo.get(0);
            session.setAttribute("userId", userInfo.getUserId());  // 세션에 사용자 정보 저장
            session.setAttribute("userName", userInfo.getUserName());
            session.setAttribute("userRole", userInfo.getRole());
            session.setAttribute("userSeq", userInfo.getUserSeq());
            return ResponseEntity.ok("로그인 성공");
        }else{
            return ResponseEntity.status(401).body("로그인 실패");
        }
    }

    @RequestMapping("/business/getSessionInfo")
    public ResponseEntity<Object> getSessionInfo(WebVO vo, HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId != null) {
            vo.setUserId(userId);
            vo.setUserSeq((Integer) session.getAttribute("userSeq"));
            vo.setUserName((String) session.getAttribute("userName"));
            vo.setRole((String) session.getAttribute("userRole"));

            return ResponseEntity.ok(vo);
        }else{
            return ResponseEntity.status(401).body("세션 정보 없음");
        }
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
    public Map<String, Object> getBusinessInfo(@RequestBody WebVO vo) {
        int total = webService.countTotalBusinesses(vo);
        vo.setTotal(total);

        List<WebVO> businesses = webService.selectBusinessInfo(vo); // 페이징 처리된 데이터 조회

        Map<String, Object> response = new HashMap<>();
        response.put("businesses", businesses); // 조회 결과
        response.put("total", vo.getTotal()); // 총 개수 포함

        return response;
    }

    @GetMapping("/business/getRegistNum")
    public List<WebVO> selectRegistNumAll() {
        return webService.selectRegistNumAll();
    }

    @RequestMapping(value = "/business/setRegistNum", method = RequestMethod.POST)
    public int updateRegistNumAll(WebVO vo) {
        return webService.updateBussinessStatus(vo);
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
        emailService.sendMail(vo);
    }

    @RequestMapping(value= "/business/updateUser", method =RequestMethod.POST)
    public int updateUserInfo(@RequestBody WebVO vo) {
        vo.setIsApproved(vo.getIsApproved());
        return webService.updateUserInfo(vo);
    }

    @RequestMapping(value= "/business/bSttCdUp", method =RequestMethod.POST)
    public int updateBussinessStatus(@RequestBody WebVO vo) {
//        String userSeq = (String) session.getAttribute("userSeq");
        //Integer.parseInt(userSeq)
        vo.setUserSeq(24);
        webService.insertApiLog(vo);
        // WebVO 객체에 데이터 설정
        return webService.updateBussinessStatus(vo);
    }

    @RequestMapping(value = "/business/insertBusinessWste", method =RequestMethod.POST)
    public int saveBusinesses(@RequestBody WebVO vo) {
        int getBusinessId = webService.getBusinessId(vo);
        vo.setBusinessId(getBusinessId);
        if(getBusinessId != 0) {
            int insert=webService.insertBusinessWste(vo);
            return insert;
        }else{
            return -1;
        }
    }
}
