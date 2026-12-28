package com.back.boundedContext.cash.domain;

// 돈이 거쳐가는 홀딩 지갑 아이디
// 구매자 지갑이랑 별개
// 실제 서비스시 비관적 락 접근이 필요함
public class CashPolicy {
    public static final int HOLDING_MEMBER_ID = 2;
}
