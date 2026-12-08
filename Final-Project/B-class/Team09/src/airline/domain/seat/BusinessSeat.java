package airline.domain.seat;

/** 비즈니스석 좌석 */
public class BusinessSeat extends Seat {

    /** 행 번호와 열 문자로 비즈니스석을 만든다. */
    public BusinessSeat(int row, char column) {
        super(row, column);
    }

    /** 좌석 등급 BUSINESS를 반환한다. */
    @Override
    public CabinClass getCabin() {
        return CabinClass.BUSINESS;
    }

    /** 좌석 설명 문구를 반환한다. */
    @Override
    public String getDescription() {
        return "비즈니스석 (2-2 배열)";
    }
}
