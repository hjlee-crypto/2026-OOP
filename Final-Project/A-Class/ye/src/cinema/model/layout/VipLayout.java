package cinema.model.layout;

import cinema.model.seat.CoupleSeat;
import cinema.model.seat.NormalSeat;
import cinema.model.seat.Seat;
import cinema.model.seat.VipSeat;

/** VIP관 배치: H열 커플석, E·F열 VIP석, 나머지 일반석 */
// [검토] 과제 A에서 새로 추가한 배치. StandardLayout과 딱 한 군데(E·F열 PremiumSeat → VipSeat)만 다름
//        이 클래스를 추가할 때 SeatMap·Screening·PriceCalculator는 수정하지 않음 (OCP)
// [검토] 사용처: 예시 데이터의 11:00 3D 회차(SampleData), 관리자 화면 상영관 드롭다운의 "VIP관"
//        FeatureTest: VIP관 E5는 VIP석, 일반관 E5는 프리미엄석인지 확인
public class VipLayout implements SeatLayout {

    @Override
    public String getName() {
        return "VIP관";
    }

    @Override
    public Seat createSeat(char row, int number) {
        if (row == 'H') {
            return new CoupleSeat(row, number);
        }
        if (row == 'E' || row == 'F') {
            return new VipSeat(row, number);
        }
        return new NormalSeat(row, number);
    }

    /** 드롭다운에 이름이 보이도록 */
    @Override
    public String toString() {
        return getName();
    }
}
