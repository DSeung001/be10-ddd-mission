package com.back.boundedContext.cash.domain;

// 돈이 거쳐가는 홀딩 지갑 아이디
// 구매자 지갑이랑 별개
// 실제 서비스시 비관적 락 접근이 필요함
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CashPolicy {
    public static int HOLDING_MEMBER_ID;

    @Value("${custom.global.holdingMemberId}")
    public void setHoldingMemberId(int id) {
        HOLDING_MEMBER_ID = id;
    }
}
