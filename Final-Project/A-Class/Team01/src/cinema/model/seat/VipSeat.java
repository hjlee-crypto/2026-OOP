package cinema.model.seat;

/** VIP석 - 넓은 리클라이너 좌석 */
// [검토] 설계 개선 과제 A에서 추가한 클래스. VIP관(VipLayout)의 E·F열에만 배치됨
//        추가할 때 Seat·PriceCalculator·SeatMap은 하나도 안 고침 → 클래스 추가만으로 확장 (OCP)
//        화면에서는 ReservationPanel.SEAT_COLORS에 "VIP석" 색만 추가함
//        FeatureTest: VIP관 E5가 VIP석인지, VIP석 3D 성인 = 20,000 + 3,000 = 23,000원인지 확인
public class VipSeat extends Seat {

    private static final long serialVersionUID = 1L;

    private static final int BASE_PRICE = 20000;

    public VipSeat(char row, int number) {
        super(row, number);   // [검토] 행·번호 초기화는 부모에게 맡김
    }

    @Override
    public int getBasePrice() {
        return BASE_PRICE;
    }

    @Override
    public String getTypeName() {
        return "VIP석";
    }
}
