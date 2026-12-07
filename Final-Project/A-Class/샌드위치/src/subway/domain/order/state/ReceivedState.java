package subway.domain.order.state;

/** 접수: 제조 시작 또는 고객 취소가 가능 */
public class ReceivedState extends AbstractOrderState {

    @Override
    public String getName() {
        return "접수";
    }

    @Override
    public OrderState startPreparing() {
        return new PreparingState();
    }

    @Override
    public OrderState cancel() {
        return new CancelledState();
    }
}
