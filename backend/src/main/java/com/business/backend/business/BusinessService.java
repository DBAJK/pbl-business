package com.business.backend.business;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessService {

    private final BusinessMapper businessMapper;

    public List<Business> search(BusinessSearchCondition condition) {
        return businessMapper.search(condition);
    }

    public int count(BusinessSearchCondition condition) {
        return businessMapper.count(condition);
    }

    /** 등록된 사업장이면 폐기물 처리 방법을 저장하고 true, 등록되지 않은 사업장이면 false */
    @Transactional
    public boolean registerWaste(WasteRegisterRequest request) {
        Integer businessId = businessMapper.findBusinessId(
                request.businessName(), request.registrationNumber(), request.detailedAddress());
        if (businessId == null) {
            return false;
        }
        businessMapper.insertWaste(businessId, request);
        return true;
    }

    /** 진위 확인 결과 반영 + API 호출 이력 저장 */
    @Transactional
    public void applyStatus(StatusUpdateRequest request, Integer userSeq) {
        businessMapper.updateVerificationStatus(request.registrationNumber(), request.verificationStatus());
        businessMapper.insertApiLog(userSeq, request.registrationNumber(), request.responseData(), request.statusCode());
    }
}
