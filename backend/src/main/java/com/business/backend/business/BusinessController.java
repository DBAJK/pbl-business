package com.business.backend.business;

import com.business.backend.common.PageResponse;
import com.business.backend.common.SessionUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/businesses")
@RequiredArgsConstructor
public class BusinessController {

    private final BusinessService businessService;
    private final BusinessVerifier businessVerifier;

    /** 사업장 검색 (서버 페이징) : ?businessName=&registrationNumber=&detailedAddress=&processMthCd=&page=1&size=20 */
    @GetMapping
    public PageResponse<Business> search(BusinessSearchCondition condition) {
        return businessService.search(condition);
    }

    @PostMapping("/waste")
    public ResponseEntity<?> registerWaste(@RequestBody @Valid WasteRegisterRequest request) {
        if (!businessService.registerWaste(request)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "등록된 폐기물 처리 사업장이 아닙니다. 사업장 정보를 확인해주세요."));
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /** 국세청 API 로 사업자 진위(계속 · 휴업 · 폐업)를 확인하고 반영한다. 서비스 키는 서버에만 있다 */
    @PostMapping("/{registrationNumber}/verify")
    public VerificationResult verify(@PathVariable String registrationNumber,
                                     @SessionAttribute(SessionUser.KEY) SessionUser user) {
        return businessVerifier.verify(registrationNumber, user.userSeq());
    }
}
