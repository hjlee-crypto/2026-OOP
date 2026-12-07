package subway.domain.order.state;

/** 취소: 어떤 전이도 불가 */
public class CancelledState extends AbstractOrderState {

    @Override
    public String getName() {
        return "취소";
    }

    @Override
    public boolean isFinished() {
        return true;
    }
}
