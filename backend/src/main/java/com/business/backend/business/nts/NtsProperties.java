package com.business.backend.business.nts;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 국세청 사업자등록 상태조회 API 설정 (application.yml 의 nts.*)
 *
 * @param baseUrl    API 기본 주소
 * @param serviceKey 공공데이터포털 '디코딩' 인증키 (요청 시 URL 인코딩)
 * @param batchCron  전체 사업자 상태 일괄 갱신 주기
 */
@ConfigurationProperties(prefix = "nts")
public record NtsProperties(String baseUrl, String serviceKey, String batchCron) {
}
