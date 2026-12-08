package com.team.cinema.payment.domain;

/** 결제 요금의 항목별 금액과 최종 금액을 저장하는 클래스 */
public class FareBreakdown {

    private final int adultTotal; //성인 총 요금
    private final int youthTotal; // 청소년 총 요금
    private final int seatSurcharge; // 좌석 추가 요금
    private final int totalPrice; // 최종 결제 금액

    /** 생성자. 항목별 요금을 전달받아 객체를 생성함 */
    public FareBreakdown(
            int adultTotal,
            int youthTotal,
            int seatSurcharge
    ) {
        this.adultTotal = adultTotal;
        this.youthTotal = youthTotal;
        this.seatSurcharge = seatSurcharge;
        this.totalPrice = adultTotal + youthTotal + seatSurcharge;
    }

    /** 성인 총 요금, 청소년 총 요금, 좌석 추가 요금, 최종 결제 금액 반환 */
    public int getAdultTotal() {
        return adultTotal;
    }

    public int getYouthTotal() {
        return youthTotal;
    }

    public int getSeatSurcharge() {
        return seatSurcharge;
    }

    public int getTotalPrice() {
        return totalPrice;
    }
}