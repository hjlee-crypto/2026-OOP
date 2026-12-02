package cinema.policy;

/** 대학생 - 15% 할인 */
// [검토] 과제 B에서 추가한 관객 유형. AudienceType만 구현하고 Main의 관객 유형 목록에 한 줄 추가함
//        → PriceCalculator·ReservationPanel은 수정 없이 예매 화면에 대학생 인원 조절기가 생김 (OCP 확인)
//        FeatureTest: 일반석 2D 대학생 12,000 - 1,800 = 10,200원
// [검토] canWatch()는 오버라이딩하지 않음 → 대학생은 19세 영화도 예매 가능
public class Student implements AudienceType {

    private static final long serialVersionUID = 1L;

    private static final int DISCOUNT_RATE = 15;   // %

    @Override
    public String getName() {
        return "대학생";
    }

    @Override
    public String getDescription() {
        return "15% 할인";
    }

    @Override
    public int applyDiscount(int price) {
        return price - price * DISCOUNT_RATE / 100;
    }
}
