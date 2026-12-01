package com.business.backend.common;

import com.business.backend.business.nts.NtsApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** API 공통 오류 응답 : { "message": "..." } */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 외부(국세청) API 장애는 502 로 구분해 화면에서 안내한다 */
    @ExceptionHandler(NtsApiException.class)
    public ResponseEntity<Map<String, String>> handleNtsApi(NtsApiException e) {
        log.warn("국세청 API 오류", e);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("message", "국세청 사업자 상태조회에 실패했습니다. 잠시 후 다시 시도해주세요."));
    }
}
