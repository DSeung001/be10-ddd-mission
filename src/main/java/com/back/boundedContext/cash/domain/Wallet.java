package com.back.boundedContext.cash.domain;

import com.back.global.jpa.entity.BaseManualIdAndTime;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CASH_WALLET")
@NoArgsConstructor
@Getter
public class Wallet extends BaseManualIdAndTime {
    // 도메인상 회원 1명당 지갑 1개(1:1)이지만 @OneToOne 대신 @ManyToOne을 사용하는 이유
    // - 1:1 보장: 지갑 PK를 회원 id로 지정(super(holder.getId()))하므로 같은 회원의 지갑은 PK 중복으로 생성 불가
    // - 지연 로딩 문제 회피: @OneToOne 양방향은 FK 없는 쪽에서 LAZY가 동작하지 않는 문제가 있음
    // - 확장 고려: 추후 회원당 지갑이 여러 개(포인트/통화별 등)가 되면 매핑은 그대로 두고 PK 전략만 바꾸면 됨
    @ManyToOne(fetch = FetchType.LAZY)
    private CashMember holder;

    public Wallet(CashMember holder){
        super(holder.getId());
        this.holder = holder;
    }
}
