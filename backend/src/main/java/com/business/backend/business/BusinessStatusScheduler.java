package com.business.backend.business;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 매일 전체 사업자 상태를 국세청 기준으로 갱신 (기존 Node 스케줄러 대체) */
@Component
@RequiredArgsConstructor
public class BusinessStatusScheduler {

    private final BusinessVerifier businessVerifier;

    @Scheduled(cron = "${nts.batch-cron}", zone = "Asia/Seoul")
    public void refreshAll() {
        businessVerifier.verifyAll();
    }
}
