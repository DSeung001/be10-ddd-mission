package com.back.boundedContext.cash.domain;

import com.back.global.jpa.entity.BaseEntity;
import com.back.global.jpa.entity.BaseManualIdAndTime;
import com.back.shared.cash.dto.WalletDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;


/*
* JPA(Jakarta Persistence)에서 엔티티의 영속성 전이(CascadeType) 상수
* PERSIST와 REMOVE를 클래스 이름 없이 바로 쓰기 위해 정적 임포트(static import)하는 구문
* PERSIST: 부모 영속화시 관련 자식도 함께 저장
* REMOVE: 부모 엔티티 삭제시 연관된 자식도 함께 삭제
* */
import static jakarta.persistence.CascadeType.PERSIST;
import static jakarta.persistence.CascadeType.REMOVE;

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

    @Getter
    private long balance;

    @OneToMany(mappedBy = "wallet", cascade = {PERSIST, REMOVE}, orphanRemoval = true)
    private List<CashLog> cashLogs = new ArrayList<>();

    public Wallet(CashMember holder) {
        super(holder.getId());
        this.holder = holder;
    }

    public WalletDto toDto() {
        return new WalletDto(
                getId(),
                getCreateDate(),
                getModifyDate(),
                holder.getId(),
                holder.getUsername(),
                balance
        );
    }

    public boolean hasBalance() {
        return balance > 0;
    }

    // 입금 入金, 오버라이딩이긴 한데 맞추는구나 이걸로
    public void credit(long amount, CashLog.EventType eventType, String relTypeCode, int relId) {
        balance += amount;
        addCashLog(amount, eventType, relTypeCode, relId);
    }
    public void credit(long amount, CashLog.EventType eventType, BaseEntity rel) {
        credit(amount, eventType, rel.getModelTypeCode(), rel.getId());
    }
    public void credit(long amount, CashLog.EventType eventType) {
        credit(amount, eventType, holder);
    }

    // 출금 出金
    public void debit(long amount, CashLog.EventType eventType, String relTypeCode, int relId) {
        balance -= amount;
        addCashLog(-amount, eventType, relTypeCode, relId);
    }
    public void debit(long amount, CashLog.EventType eventType, BaseEntity rel) {
        debit(amount, eventType, rel.getModelTypeCode(), rel.getId());
    }
    public void debit(long amount, CashLog.EventType eventType) {
        debit(amount, eventType, holder);
    }

    private CashLog addCashLog(long amount, CashLog.EventType eventType, String relTypeCode, int relId){
        CashLog cashLog = new CashLog(
                eventType,
                relTypeCode,
                relId,
                holder,
                this,
                amount,
                balance
        );
        cashLogs.add(cashLog);
        return cashLog;
    }
}
