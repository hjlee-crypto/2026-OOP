package subway.domain.order.state;

/** 완료: 어떤 전이도 불가 */
public class CompletedState extends AbstractOrderState {

    @Override
    public String getName() {
        return "완료";
    }

    @Override
    public boolean isFinished() {
        return true;
    }
}
