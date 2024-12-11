package com.business.backend.Service;

import com.business.backend.DAO.WebDAO;
import com.business.backend.WebVO.WebVO;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class WebService {
    @Autowired(required=false)
    private WebDAO webDAO;

    public List<WebVO> LoginCheck(WebVO vo) {
        String encryptedPassword = encryptPassword(vo.getPassword());
        vo.setPassword(encryptedPassword);

        return webDAO.LoginCheck(vo);
    }

    public List<WebVO> selectBusinessInfo(WebVO vo){
        //int offset = (page - 1) * itemsPerPage;
        return webDAO.selectBusinessInfo(vo);
    }

    public List<WebVO> selectRegistNumAll(){
        return webDAO.selectRegistNumAll();
    }

    public int countTotalBusinesses(WebVO vo) {
        return webDAO.countTotalBusinesses(vo); // 총 데이터 개수를 반환하는 메서드
    }

    public List<WebVO> getUserInfo(WebVO vo){
        return webDAO.getUserInfo(vo);
    }

    public int insertUserInfo(WebVO vo){
        // 비밀번호 암호화
        String encryptedPassword = encryptPassword(vo.getPassword());
        vo.setPassword(encryptedPassword);

        // DB 저장
        return webDAO.insertUserInfo(vo);
    }
    // 비밀번호 암호화
    private String encryptPassword(String password) {
        try {
            // SHA-256 해시 생성
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            // 비밀번호만을 암호화
            byte[] hashedPassword = md.digest(password.getBytes());

            // Base64로 인코딩하여 문자열 반환
            return Base64.getEncoder().encodeToString(hashedPassword);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    public int updateUserInfo(WebVO vo){
        return webDAO.updateUserInfo(vo);
    }

    public int updateBussinessStatus(WebVO vo){
        return webDAO.updateBussinessStatus(vo);
    }

    public int insertBusinessWste(WebVO vo) {
        return webDAO.insertBusinessWste(vo);
    }

    public int getBusinessId(WebVO vo){
        return webDAO.getBusinessId(vo);
    }

    public void insertApiLog(WebVO vo){
        webDAO.insertApiLog(vo);
    }
}
