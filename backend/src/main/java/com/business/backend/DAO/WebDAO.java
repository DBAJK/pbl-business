package com.business.backend.DAO;

import com.business.backend.WebVO.WebVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WebDAO {
    int LoginCheck (WebVO webVO);

    List<WebVO> selectBusinessInfo(WebVO webVO);

}
