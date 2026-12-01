package com.business.backend.config;

import com.business.backend.business.nts.NtsProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** 국세청 API 설정 바인딩 + 사업자 상태 일괄 갱신 스케줄 활성화 */
@Configuration
@EnableScheduling
@EnableConfigurationProperties(NtsProperties.class)
public class NtsConfig {
}
