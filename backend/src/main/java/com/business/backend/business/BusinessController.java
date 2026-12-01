package com.business.backend.business;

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

    @GetMapping
    public Map<String, Object> search(BusinessSearchCondition condition) {
        return Map.of(
                "businesses", businessService.search(condition),
                "total", businessService.count(condition)
        );
    }

    @PostMapping("/waste")
    public ResponseEntity<?> registerWaste(@RequestBody @Valid WasteRegisterRequest request) {
        if (!businessService.registerWaste(request)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "등록된 폐기물 처리 사업장이 아닙니다. 사업장 정보를 확인해주세요."));
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/status")
    public ResponseEntity<Void> applyStatus(@RequestBody @Valid StatusUpdateRequest request,
                                            @SessionAttribute(name = SessionUser.KEY, required = false) SessionUser user) {
        businessService.applyStatus(request, user == null ? null : user.userSeq());
        return ResponseEntity.noContent().build();
    }
}
