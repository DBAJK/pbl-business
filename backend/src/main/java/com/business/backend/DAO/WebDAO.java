package com.business.backend.DAO;

import com.business.backend.WebVO.WebVO;
import org.apache.catalina.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WebDAO {
    List<WebVO> LoginCheck (WebVO webVO);

    List<WebVO> selectBusinessInfo(WebVO vo);

    List<WebVO> selectRegistNumAll();

    int countTotalBusinesses(WebVO webVO);

    List<WebVO> getUserInfo(WebVO webVO);

    int insertUserInfo(WebVO webVO);

    void insertEmail(WebVO webVO);

    void insertApiLog(WebVO webVO);

    int updateUserInfo(WebVO webVO);

    int updateBussinessStatus(WebVO webVO);

    int insertBusinessWste(WebVO webVO);

    int getBusinessId(WebVO webVO);
}
