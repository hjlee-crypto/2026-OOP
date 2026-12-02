package cinema.model.seat;

/** 일반석 */
// [검토] 자식 좌석 4개(NormalSeat, PremiumSeat, CoupleSeat, VipSeat)는 모두 구조가 같음
//        - 하는 것: 요금(getBasePrice)과 이름(getTypeName)만 정의
//        - 안 하는 것: 예약·취소·좌석 코드 → 전부 부모 Seat에 한 번만 있음 (상속으로 코드 중복 제거)
//        → 새 좌석 종류(예: 장애인석)를 추가하려면 Seat를 상속한 클래스 하나 + 배치 규칙(SeatLayout)에 한 줄이면 됨
public class NormalSeat extends Seat {

    private static final long serialVersionUID = 1L;

    // [검토] 요금을 숫자로 바로 쓰지 않고 상수로 둠 → 가격이 바뀌면 여기 한 줄만 고치면 됨
    private static final int BASE_PRICE = 12000;

    // [검토] 누가 만드나: StandardLayout·VipLayout의 createSeat() (A~D, G열)
    public NormalSeat(char row, int number) {
        super(row, number);   // 부모(Seat)의 생성자로 행·번호 초기화
    }

    // [검토] @Override: 부모의 추상 메소드를 구현한다는 표시. 이름을 틀리게 쓰면 컴파일러가 잡아 줌
    @Override
    public int getBasePrice() {
        return BASE_PRICE;
    }

    @Override
    public String getTypeName() {
        return "일반석";
    }
}
