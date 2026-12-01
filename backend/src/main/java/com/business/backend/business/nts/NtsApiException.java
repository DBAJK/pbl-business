package com.business.backend.business.nts;

/** 국세청 API 호출 실패 (통신 오류 · 비정상 응답) */
public class NtsApiException extends RuntimeException {

    public NtsApiException(String message) {
        super(message);
    }

    public NtsApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
