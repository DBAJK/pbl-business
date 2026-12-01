package com.business.backend.business;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BusinessMapper {

    List<Business> search(BusinessSearchCondition condition);

    int count(BusinessSearchCondition condition);

    List<String> findAllRegistrationNumbers();

    int updateVerificationStatus(@Param("registrationNumber") String registrationNumber,
                                 @Param("verificationStatus") String verificationStatus);

    Integer findBusinessId(@Param("businessName") String businessName,
                           @Param("registrationNumber") String registrationNumber,
                           @Param("detailedAddress") String detailedAddress);

    int insertWaste(@Param("businessId") int businessId,
                    @Param("request") WasteRegisterRequest request);

    int insertApiLog(@Param("userSeq") Integer userSeq,
                     @Param("requestBody") String requestBody,
                     @Param("responseBody") String responseBody,
                     @Param("statusCode") String statusCode);
}
