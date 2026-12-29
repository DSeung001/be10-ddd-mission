package com.back.shared.market.out;

import com.back.boundedContext.market.domain.OrderItem;
import com.back.shared.market.dto.OrderItemDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class MarketApiClient {
    private final RestClient restClient;

    public MarketApiClient(@Value("${custom.global.internalBackUrl}") String internalBackUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(internalBackUrl + "/api/v1/market")
                .build();
    }

    // 제네릭 타입 소거(Type Erasure)는 컴파일 시점에만 제네릭 타입을 검사하고,
    // 컴파일이 끝나면 바이트코드에서 제네릭 타입 정보(<T>, <String> 등)를
    // 지워버리는 자바 컴파일러의 동작 방t식으로 하위호완과 런타임 과정중에 오버헤드를 방지하기 위함

    // 자바의 제네릭 타입 소거(Type Erasure) 때문에 런타임에 사라지는
    // 제네릭 타입 정보를 유지해서 넘기기 위해 Spring이 제공하는
    // 추상 클래스(Super Type Token
    public List<OrderItemDto> getOrderItems(int id) {
        return restClient
                .get()
                .uri("/orders/%d/items".formatted(id))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }
}
