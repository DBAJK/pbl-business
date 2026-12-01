package com.business.backend.business;

import com.business.backend.business.nts.NtsApiException;
import com.business.backend.business.nts.NtsClient;
import com.business.backend.business.nts.NtsStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 국세청 API 로 사업자 상태를 조회해 반영한다.
 * 외부 호출은 트랜잭션 밖에서 하고, DB 반영만 BusinessService 트랜잭션으로 처리한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BusinessVerifier {

    private final NtsClient ntsClient;
    private final BusinessService businessService;

    /** 화면의 '확인' 버튼 : 사업자 1건 */
    public VerificationResult verify(String registrationNumber, Integer userSeq) {
        String normalized = normalize(registrationNumber);
        List<NtsStatus> statuses = ntsClient.fetchStatuses(List.of(normalized));
        NtsStatus status = statuses.stream()
                .filter(s -> normalized.equals(s.registrationNumber()))
                .findFirst()
                .orElseThrow(() -> new NtsApiException("조회 결과에 요청한 사업자번호가 없습니다."));

        businessService.applyStatus(registrationNumber, status, userSeq);
        return new VerificationResult(registrationNumber, status.statusCode(), status.isRegistered());
    }

    /**
     * 일괄 갱신 : 전체 사업자를 100건씩 나눠 조회한다.
     * 한 묶음이 실패해도 나머지 묶음은 계속 처리하고, 결과는 로그로 남긴다.
     *
     * @return 상태를 반영한 사업자 수
     */
    public int verifyAll() {
        // 국세청 조회용 번호(숫자만) → DB 에 저장된 원래 번호
        Map<String, String> originals = new LinkedHashMap<>();
        for (String registrationNumber : businessService.findAllRegistrationNumbers()) {
            originals.putIfAbsent(normalize(registrationNumber), registrationNumber);
        }

        List<String> numbers = new ArrayList<>(originals.keySet());
        int applied = 0;
        int failedChunks = 0;
        for (int from = 0; from < numbers.size(); from += NtsClient.MAX_BATCH_SIZE) {
            List<String> chunk = numbers.subList(from, Math.min(from + NtsClient.MAX_BATCH_SIZE, numbers.size()));
            try {
                for (NtsStatus status : ntsClient.fetchStatuses(chunk)) {
                    String original = originals.get(status.registrationNumber());
                    if (original != null) {
                        businessService.applyStatus(original, status, null);
                        applied++;
                    }
                }
            } catch (RuntimeException e) {
                failedChunks++;
                log.error("사업자 상태 일괄 갱신 실패 ({} ~ {}번째)", from + 1, from + chunk.size(), e);
            }
        }
        log.info("사업자 상태 일괄 갱신 완료 : 대상 {}건, 반영 {}건, 실패 묶음 {}개", numbers.size(), applied, failedChunks);
        return applied;
    }

    /** 국세청 API 는 하이픈 없는 숫자 10자리만 받는다 */
    private String normalize(String registrationNumber) {
        return registrationNumber == null ? "" : registrationNumber.replaceAll("\\D", "");
    }
}
