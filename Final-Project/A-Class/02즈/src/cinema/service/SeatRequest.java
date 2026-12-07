package cinema.service;

import cinema.model.CustomerType;

/** 예약 요청 1건: 좌석 번호와 관람자 나이. */
public record SeatRequest(String seatCode, int age) {

    /** 인원 유형(성인/청소년/...)으로 요청을 만든다. 나이는 유형의 대표 나이를 사용한다. */
    public static SeatRequest of(String seatCode, CustomerType type) {
        return new SeatRequest(seatCode, type.getRepresentativeAge());
    }
}
