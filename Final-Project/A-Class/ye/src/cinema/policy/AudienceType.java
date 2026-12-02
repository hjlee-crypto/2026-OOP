package cinema.policy;

import cinema.model.Movie;

import java.io.Serializable;

/**
 * 관객 유형(성인 / 청소년 / 경로 / 대학생)의 "약속(규약)".
 *
 * 관객 유형마다 할인 방식이 완전히 다르다.
 *   - 성인  : 할인 없음
 *   - 청소년: 20% 비율 할인 + 19세 영화 관람 불가
 *   - 경로  : 5,000원 정액 할인
 *   - 대학생: 15% 비율 할인
 * 요금 계산기는 상대가 어떤 유형인지 몰라도 applyDiscount()만 호출하면 된다. (다형성)
 */
// [검토] 대학생(Student)은 과제 B에서 추가됨 → 주석의 유형 목록에 대학생을 추가함
// [검토] 추상 클래스가 아니라 인터페이스인 이유: 관객 유형끼리 공유할 데이터(필드)가 없고,
//        "할인한다, 볼 수 있는지 판단한다"는 약속만 필요함. 할인 방식도 비율·정액·없음으로 제각각
// [검토] Serializable을 상속한 이유: 표(Ticket)가 관객 유형을 가지고 있고, 예약이 파일에 저장될 때 같이 저장됨
//        (반대로 TimeDiscountPolicy는 어디에도 저장되지 않아서 Serializable이 아님)
// [검토] 어떤 유형을 쓸지는 Main에서 List<AudienceType>으로 만들어 예매 화면에 넘김
//        → 새 유형을 추가해도 PriceCalculator·ReservationPanel은 수정하지 않음 (OCP)
public interface AudienceType extends Serializable {

    /** 화면 표시용 이름 */
    String getName();

    /** 화면에 보여줄 할인 설명 (예: "20% 할인") */
    // [검토] 예매 화면 인원 조절기 옆에 이름과 함께 표시됨 (ReservationPanel)
    String getDescription();

    /** 할인을 적용한 가격을 돌려준다. */
    // [검토] PriceCalculator.compute() ④에서 호출. 시간대 할인까지 끝난 가격을 받아서 마지막으로 할인함
    int applyDiscount(int price);

    /**
     * 이 관객이 해당 영화를 볼 수 있는지.
     * 대부분은 볼 수 있으므로 기본(default) 구현을 true로 두고,
     * 제한이 있는 유형(청소년)만 오버라이딩한다.
     */
    // [검토] default 메소드: 인터페이스인데도 기본 몸통을 가질 수 있음 (Java 8부터)
    //        → Adult·Senior·Student는 이 메소드를 안 써도 되고, Youth만 오버라이딩함
    //        호출하는 곳: ReservationService.validate() — "청소년이면" 같은 if문 없이 각 유형에게 물어봄
    default boolean canWatch(Movie movie) {
        return true;
    }
}
