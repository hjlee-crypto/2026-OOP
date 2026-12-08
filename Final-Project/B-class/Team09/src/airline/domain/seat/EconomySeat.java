package airline.domain.seat;

/** 일반석 좌석 */
public class EconomySeat extends Seat {

    /** 행 번호와 열 문자로 일반석을 만든다. */
    public EconomySeat(int row, char column) {
        super(row, column);
    }

    /** 좌석 등급 ECONOMY를 반환한다. */
    @Override
    public CabinClass getCabin() {
        return CabinClass.ECONOMY;
    }
}
