package com.business.backend.mail;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MailMapper {

    int insertEmail(@Param("userSeq") Integer userSeq, @Param("request") MailRequest request);
}
