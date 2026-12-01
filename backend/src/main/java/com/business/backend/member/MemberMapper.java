package com.business.backend.member;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MemberMapper {

    Member findByUserId(String userId);

    boolean existsByUserId(String userId);

    int insert(Member member);

    int updatePassword(@Param("userId") String userId, @Param("password") String password);

    List<MemberSummary> findAll();

    int updateApproval(@Param("userId") String userId, @Param("approved") boolean approved);
}
