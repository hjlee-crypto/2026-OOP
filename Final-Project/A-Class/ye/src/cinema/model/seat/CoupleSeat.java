package cinema.model.seat;

/** 커플석 - 맨 뒷줄 2인 소파형 좌석의 한 자리 */
// [검토] 일반관·VIP관 모두 H열에 배치됨
//        2인 소파지만 객체는 한 자리씩 따로 만듦 → 14,000원은 '1인' 요금이고, 두 자리를 각각 선택·예약함
public class CoupleSeat extends Seat {

    private static final long serialVersionUID = 1L;

    private static final int BASE_PRICE = 14000;

    public CoupleSeat(char row, int number) {
        super(row, number);   // [검토] 행·번호 초기화는 부모에게 맡김
    }

    @Override
    public int getBasePrice() {
        return BASE_PRICE;
    }

    @Override
    public String getTypeName() {
        return "커플석";
    }
}
