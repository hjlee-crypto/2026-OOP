package subway.domain.order.state;

/** 제조 중: 완료 처리만 가능 (이미 만들기 시작했으므로 취소 불가) */
public class PreparingState extends AbstractOrderState {

    @Override
    public String getName() {
        return "제조 중";
    }

    @Override
    public OrderState complete() {
        return new CompletedState();
    }
}
