package com.business.backend.Service;

import com.business.backend.DAO.WebDAO;
import com.business.backend.WebVO.WebVO;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WebService {
    @Autowired(required=false)
    private WebDAO webDAO;

    public List<WebVO> LoginCheck(WebVO vo) {
        // 여기서 실제 인증 로직을 수행합니다. 예시로, 하드코딩된 값과 비교하는 코드
        return webDAO.LoginCheck(vo);
    }

    public List<WebVO> selectBusinessInfo(WebVO vo){
        //int offset = (page - 1) * itemsPerPage;
        return webDAO.selectBusinessInfo(vo);
    }

    public int countTotalBusinesses(WebVO vo) {
        return webDAO.countTotalBusinesses(vo); // 총 데이터 개수를 반환하는 메서드
    }

    public List<WebVO> getUserInfo(WebVO vo){
        return webDAO.getUserInfo(vo);
    }

    public int insertUserInfo(WebVO vo){
        int num = webDAO.insertUserInfo(vo);
        return num;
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

}
