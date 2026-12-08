package com.team.cinema.seat.domain;

/**
 * 예약이 알아야 하는 결제 정보. 결제 파트의 Payment 가 구현한다.
 * 예약(Reservation)은 결제 파트의 클래스를 직접 알지 못하고 이 규약만 안다.
 */
public interface Charge {
    int getAmount();
    boolean isCancelled();
    /** 결제 취소(환불) */
    void cancel();
}
