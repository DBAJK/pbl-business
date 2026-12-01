package com.business.backend.business.nts;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 국세청 사업자등록 상태조회 API 클라이언트.
 * 서비스 키는 서버에만 두고, 화면 · 배치 모두 이 클라이언트를 거쳐 호출한다.
 */
@Component
public class NtsClient {

    /** API 한 번에 조회할 수 있는 최대 사업자 수 */
    public static final int MAX_BATCH_SIZE = 100;

    private final RestClient restClient;
    private final NtsProperties properties;

    public NtsClient(RestClient.Builder builder, NtsProperties properties) {
        this.restClient = builder.baseUrl(properties.baseUrl()).build();
        this.properties = properties;
    }

    /**
     * 사업자 상태 조회. registrationNumbers 는 숫자 10자리, 최대 100건.
     * 국세청에 없는 번호는 statusCode 가 빈 값으로 돌아온다.
     */
    public List<NtsStatus> fetchStatuses(List<String> registrationNumbers) {
        if (registrationNumbers.isEmpty()) {
            return List.of();
        }
        if (registrationNumbers.size() > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException("한 번에 최대 " + MAX_BATCH_SIZE + "건까지 조회할 수 있습니다.");
        }

        JsonNode body;
        try {
            body = restClient.post()
                    // 서비스 키는 템플릿 변수로 넘겨 URL 인코딩을 맡긴다 (+ · / · = 포함)
                    .uri("/status?serviceKey={serviceKey}", properties.serviceKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(Map.of("b_no", registrationNumbers))
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientException e) {
            throw new NtsApiException("국세청 사업자 상태조회 API 호출에 실패했습니다.", e);
        }

        if (body == null || !"OK".equals(body.path("status_code").asText())) {
            throw new NtsApiException("국세청 사업자 상태조회 API 응답이 올바르지 않습니다: "
                    + (body == null ? "null" : body.path("status_code").asText()));
        }

        List<NtsStatus> result = new ArrayList<>();
        for (JsonNode item : body.path("data")) {
            result.add(new NtsStatus(
                    item.path("b_no").asText(),
                    item.path("b_stt_cd").asText(""),
                    item.toString()));
        }
        return result;
    }
}
