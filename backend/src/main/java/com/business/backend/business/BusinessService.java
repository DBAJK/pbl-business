package com.business.backend.business;

import com.business.backend.business.nts.NtsStatus;
import com.business.backend.common.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessService {

    private final BusinessMapper businessMapper;

    public PageResponse<Business> search(BusinessSearchCondition condition) {
        return new PageResponse<>(
                businessMapper.search(condition),
                businessMapper.count(condition),
                condition.getPage(),
                condition.getSize());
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

    public List<String> findAllRegistrationNumbers() {
        return businessMapper.findAllRegistrationNumbers();
    }

    /**
     * 국세청 조회 결과 반영 + 호출 이력 저장.
     * 국세청 미등록(상태 코드 없음)이면 기존 상태를 덮어쓰지 않고 이력만 남긴다.
     *
     * @param userSeq 화면에서 확인한 사용자. 일괄 배치는 null
     */
    @Transactional
    public void applyStatus(String registrationNumber, NtsStatus status, Integer userSeq) {
        if (status.isRegistered()) {
            businessMapper.updateVerificationStatus(registrationNumber, status.statusCode());
        }
        businessMapper.insertApiLog(userSeq, registrationNumber, status.rawJson(), status.statusCode());
    }
}
