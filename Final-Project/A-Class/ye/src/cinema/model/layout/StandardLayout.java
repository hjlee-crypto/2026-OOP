package cinema.model.layout;

import cinema.model.seat.CoupleSeat;
import cinema.model.seat.NormalSeat;
import cinema.model.seat.PremiumSeat;
import cinema.model.seat.Seat;

/** 일반관 배치: H열 커플석, E·F열 프리미엄석, 나머지 일반석 */
// [검토] 원래 SeatMap 안에 있던 if문 규칙을 그대로 옮겨 온 클래스 → 과제 A 이후에도 일반관 좌석은 예전과 똑같음
// [검토] 사용처: 상영관을 따로 정하지 않은 회차의 기본 배치 (Screening·CinemaService의 오버로딩된 생성자/메소드),
//        관리자 화면(AdminPanel) 상영관 드롭다운의 "일반관"
public class StandardLayout implements SeatLayout {

    @Override
    public String getName() {
        return "일반관";
    }

    // [검토] 위에서부터 차례로 검사 → H열이면 커플석, E·F열이면 프리미엄석, 둘 다 아니면 일반석(A~D, G열)
    @Override
    public Seat createSeat(char row, int number) {
        if (row == 'H') {
            return new CoupleSeat(row, number);
        }
        if (row == 'E' || row == 'F') {
            return new PremiumSeat(row, number);
        }
        return new NormalSeat(row, number);
    }

    /** 드롭다운에 이름이 보이도록 */
    // [검토] JComboBox는 항목을 화면에 쓸 때 toString()을 부름 → 오버라이딩 안 하면 "StandardLayout@1a2b" 같은 글자가 보임
    @Override
    public String toString() {
        return getName();
    }
}
