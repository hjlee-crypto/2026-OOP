package cinema.policy;

/** 성인 - 할인 없음 */
// [검토] 할인이 없어도 클래스로 따로 만든 이유: 요금 계산기가 "성인이면 건너뛰기" 같은 분기 없이
//        모든 관객에게 똑같이 applyDiscount()를 부를 수 있게 하기 위함 (받은 가격을 그대로 돌려줌)
// [검토] canWatch()는 오버라이딩하지 않음 → AudienceType의 default(true) 사용
public class Adult implements AudienceType {

    private static final long serialVersionUID = 1L;

    @Override
    public String getName() {
        return "성인";
    }

    @Override
    public String getDescription() {
        return "할인 없음";
    }

    @Override
    public int applyDiscount(int price) {
        return price;
    }
}
