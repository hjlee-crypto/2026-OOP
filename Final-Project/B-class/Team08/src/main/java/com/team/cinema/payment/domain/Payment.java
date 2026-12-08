package com.team.cinema.payment.domain;

import com.team.cinema.payment.method.PaymentMethod;
import com.team.cinema.seat.domain.Charge;

/** 결제 정보 관리 클래스. */
public class Payment implements Charge {

    private final Long id; /** 결제를 구분하기 위한 고유 ID. 객체 생성 후 변경 불가  */
    private final int amount; // 실제 결제된 금액
    private PaymentStatus status; // 결제 상태
    private final PaymentMethod method; // 사용한 결제수단 (환불할 때 사용)

    /** 결제 ID와 요금 계산 결과를 전달받아 결제 객체 생성. FareBreakdown 객체에서 최종 결제 금액을 가져옴. */
    public Payment(Long id, FareBreakdown fareBreakdown, PaymentMethod method) {
        this.method = method;
        this.id = id;
        this.amount = fareBreakdown.getTotalPrice();
        this.status = PaymentStatus.COMPLETED; /** 결제 객체가 생성되면 결제 완료 상태로 설정 */
    }

    public Long getId() {
        return id;
    }

    public int getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getMethodName() { return method.getName(); }

    public boolean isCancelled() { return status == PaymentStatus.CANCELLED; }

    /** 결제 취소 처리 */
    public void cancel() {
        if (status == PaymentStatus.CANCELLED) {
            throw new IllegalStateException("이미 취소된 결제입니다.");
        }

        method.refund(amount);   // 다형성: 수단이 무엇이든 같은 호출
        status = PaymentStatus.CANCELLED;
    }
}