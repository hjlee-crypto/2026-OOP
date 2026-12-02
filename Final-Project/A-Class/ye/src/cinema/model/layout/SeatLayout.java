package cinema.model.layout;

import cinema.model.seat.Seat;

/**
 * 좌석 배치 규칙의 규약.
 * "몇 번째 줄, 몇 번 자리에는 어떤 좌석을 놓을지"를 정한다.
 *
 * SeatMap은 이 인터페이스만 알고 있으므로,
 * 새 배치(예: VIP관)가 생겨도 SeatMap을 고치지 않고 이 인터페이스를 구현한 클래스만 추가하면 된다. (OCP)
 */
// [검토] 설계 개선 과제 A의 핵심. 예전에는 "H열 커플석, E·F열 프리미엄석" 규칙이 SeatMap.createSeat() 안 if문에 박혀 있어서
//        VIP관을 만들려면 SeatMap을 직접 고쳐야 했음 → 배치 규칙만 이 인터페이스로 떼어 냄
// [검토] 추상 클래스가 아니라 인터페이스인 이유: 배치끼리 공유할 데이터(필드)가 없고 "이름을 알려 준다, 좌석을 만든다"는 약속만 필요
// [검토] 구현 클래스: StandardLayout(일반관), VipLayout(VIP관)
public interface SeatLayout {

    /** 배치 이름 (화면 표시용) */
    // [검토] 화면 표시 말고도 Screening이 상영관 이름(hallName)으로 저장함
    //        → CinemaService가 시간 겹침을 검사할 때 "같은 상영관인지"를 이 이름으로 비교함
    String getName();

    /** 해당 위치에 놓을 좌석 객체를 만든다. */
    // [검토] 반환 타입이 부모 타입 Seat → 실제로는 NormalSeat·PremiumSeat·CoupleSeat·VipSeat 중 하나를 돌려줌 (다형성)
    //        호출하는 곳: SeatMap 생성자 (80칸을 돌면서 한 칸씩 물어봄)
    Seat createSeat(char row, int number);
}
