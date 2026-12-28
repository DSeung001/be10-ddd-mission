package com.back.boundedContext.cash.app.usecase;

import com.back.boundedContext.cash.app.support.CashSupport;
import com.back.boundedContext.cash.domain.CashLog;
import com.back.boundedContext.cash.domain.Wallet;
import com.back.global.eventPublisher.EventPublisher;
import com.back.shared.cash.event.CashOrderPaymentFailedEvent;
import com.back.shared.cash.event.CashOrderPaymentSucceededEvent;
import com.back.shared.market.dto.OrderDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashCompleteOrderPaymentUseCase {
    private final CashSupport cashSupport;
    private final EventPublisher eventPublisher;

    // Q: 이벤트로 결제를 분리한 이유
    // 프로젝트 패키지 분리를 위해 이 구조를 채택했고 트랜잭션이 분리되도 결제로그가 남기때문에 문제 발생시 보상트랜잭션으로 해결 가능
    public void completeOrderPayment(OrderDto order, long pgPaymentAmount) {
        Wallet customerWallet = cashSupport.findWalletByHolderId(order.getCustomerId()).get();
        Wallet holdingWallet = cashSupport.findHoldingWallet().get();

        // 토스 페이먼츠의 잔고 자동충전
        if (pgPaymentAmount > 0) {
            customerWallet.credit(
                    pgPaymentAmount,
                    CashLog.EventType.충전__PG결제_토스페이먼츠,
                    order.getModelTypeCode(),
                    order.getId()
            );
        }

        // 잔고 체크
        boolean canPay = customerWallet.getBalance() >= order.getSalePrice();

        if (canPay) {
            customerWallet.debit(
                    order.getSalePrice(),
                    CashLog.EventType.사용__주문결제,
                    order.getModelTypeCode(),
                    order.getId()
            );

            // 중간 지갑을 넣어 정산의 안전망 확대
            holdingWallet.credit(
                    order.getSalePrice(),
                    CashLog.EventType.임시보관__주문결제,
                    order.getModelTypeCode(),
                    order.getId()
            );

            eventPublisher.publish(
                    new CashOrderPaymentSucceededEvent(
                            order,
                            pgPaymentAmount
                    )
            );
        } else {
            eventPublisher.publish(
                    new CashOrderPaymentFailedEvent(
                            "400-1",
                            "충전은 완료했지만 %d번 주문을 결제완료처리를 하기에는 예치금이 부족합니다.".formatted(order.getId()),
                            order,
                            pgPaymentAmount,
                            order.getSalePrice() - customerWallet.getBalance()
                    )
            );
        }
    }
}