package com.business.backend.Service;

import com.business.backend.DAO.WebDAO;
import com.business.backend.WebVO.WebVO;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WebService {
    @Autowired(required=false)
    private WebDAO webDAO;

    public int LoginCheck(WebVO vo) {
        // 여기서 실제 인증 로직을 수행합니다. 예시로, 하드코딩된 값과 비교하는 코드
        int num = webDAO.LoginCheck(vo);
        return num;
    }

    public List<WebVO> selectBusinessInfo(WebVO vo){
        return webDAO.selectBusinessInfo(vo);
    }
}
