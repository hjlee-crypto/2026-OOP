package cinema.model.seat;

/** 프리미엄석 - 화면이 가장 잘 보이는 가운데 줄 */
// [검토] 일반관(StandardLayout)의 E·F열에만 배치됨. VIP관에서는 같은 자리에 VipSeat가 들어감
//        구조는 NormalSeat와 같고 요금·이름만 다름 → 요금 계산기는 이 클래스 이름을 몰라도 됨 (다형성)
public class PremiumSeat extends Seat {

    private static final long serialVersionUID = 1L;

    private static final int BASE_PRICE = 15000;

    public PremiumSeat(char row, int number) {
        super(row, number);   // [검토] 행·번호 초기화는 부모에게 맡김
    }

    @Override
    public int getBasePrice() {
        return BASE_PRICE;
    }

    @Override
    public String getTypeName() {
        return "프리미엄석";
    }
}
