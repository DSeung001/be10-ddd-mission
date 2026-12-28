package com.back.shared.market.out;

import com.back.global.exception.DomainException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 토스페이먼츠 결제 승인 API 연동 서비스.
 * 결제창 인증을 마친 결제 건을 토스에 최종 승인 요청한다.
 */
@Service
public class TossPaymentsService {

    private static final String TOSS_BASE_URL = "https://api.tosspayments.com";
    private static final String CONFIRM_PATH = "/v1/payments/confirm";

    private final RestClient tossRestClient;
    private final ObjectMapper objectMapper;

    @Value("${custom.market.toss.payments.secretKey:}")
    private String tossSecretKey;

    public TossPaymentsService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.tossRestClient = RestClient.builder()
                .baseUrl(TOSS_BASE_URL)
                .build();
    }

    // 결제 승인 요청: 성공 시 토스 응답 바디를 반환, 실패 시 DomainException 발생
    public Map<String , Object> confirmCardPayment(String paymentKey, String orderId, long amount){
        TossPaymentsConfirmRequest requestBody = new TossPaymentsConfirmRequest(
                paymentKey,
                orderId,
                amount
        );

        try {
            ResponseEntity<Map> responseEntity = createConfirmRequest(requestBody)
                    .retrieve()
                    .toEntity(Map.class);

            int httpStatus = responseEntity.getStatusCode().value();
            Map<String, Object> responseBody = responseEntity.getBody();

            if (httpStatus != 200) {
                throw createDomainExceptionFromNon200(httpStatus, responseBody);
            }

            if (responseBody == null) {
                throw new DomainException("400-EMPTY_RESPONSE", "토스 결제 승인 응답 바디가 비었습니다.");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> casted = (Map<String, Object>) responseBody;
            return casted;

        } catch (RestClientResponseException e) {
            throw createDomainExceptionFromHttpError(e);
        } catch (DomainException e) {
            throw e;
        } catch (Exception e) {
            throw new DomainException("400-TOSS_CALL_EXCEPTION", "토스 결제 승인 호출 중 예외: " + e.getMessage());
        }
    }

    private RestClient.RequestHeadersSpec<?> createConfirmRequest(TossPaymentsConfirmRequest requestBody) {
        // 토스 인증 방식: 시크릿 키를 username, 빈 문자열을 password로 하는 Basic 인증
        return tossRestClient.post()
                .uri(CONFIRM_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .headers(headers -> headers.setBasicAuth(tossSecretKey, ""))
                .body(requestBody);
    }

    // 200이 아닌 정상 수신 응답(예: 202)을 DomainException으로 변환
    private DomainException createDomainExceptionFromNon200(int httpStatus, Map responseBody) {
        if (responseBody == null) {
            return new DomainException("400-HTTP_" + httpStatus, "토스 결제 승인 실패(응답 바디 없음), HTTP " + httpStatus);
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) responseBody;

        String tossCode = extractStringOrDefault(body, "code", "HTTP_" + httpStatus);
        String tossMessage = extractStringOrDefault(body, "message", "토스 결제 승인 실패, HTTP " + httpStatus);

        return new DomainException("400-" + tossCode, tossMessage);
    }

    // 4xx/5xx 응답의 토스 에러 코드·메시지를 DomainException으로 변환
    private DomainException createDomainExceptionFromHttpError(RestClientResponseException e) {
        int httpStatus = e.getStatusCode().value();
        String rawBody = e.getResponseBodyAsString(StandardCharsets.UTF_8);

        if (rawBody == null || rawBody.isBlank()) {
            return new DomainException("400-HTTP_" + httpStatus, "토스 결제 승인 실패(빈 바디), HTTP " + httpStatus);
        }

        try {
            Map<String, Object> errorBody = objectMapper.readValue(rawBody, new TypeReference<>() {
            });
            String tossCode = extractStringOrDefault(errorBody, "code", "HTTP_" + httpStatus);
            String tossMessage = extractStringOrDefault(errorBody, "message", "토스 결제 승인 실패, HTTP " + httpStatus);
            return new DomainException("400-" + tossCode, tossMessage);
        } catch (Exception parseFail) {
            return new DomainException("400-HTTP_" + httpStatus, "토스 결제 승인 실패, HTTP " + httpStatus + " / body=" + rawBody);
        }
    }

    // 값이 없거나 비어 있으면 기본값 반환
    private String extractStringOrDefault(Map<String, Object> map, String key, String defaultValue) {
        Object value = map.get(key);
        if (value instanceof String s && !s.isBlank()) return s;
        return defaultValue;
    }


    // 결제 승인 API 요청 바디
    public record TossPaymentsConfirmRequest(String paymentKey, String orderId, long amount) {
    }
}
