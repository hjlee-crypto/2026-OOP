package subway.domain.order.state;

import subway.exception.InvalidOrderStateException;

/**
 * 모든 전이를 "불가"로 기본 구현해 둔 부모 클래스.
 * 하위 상태는 자기에게 허용된 전이만 오버라이딩한다 (상속 + 오버라이딩).
 */
public abstract class AbstractOrderState implements OrderState {

    @Override
    public OrderState startPreparing() {
        throw reject("제조 시작");
    }

    @Override
    public OrderState complete() {
        throw reject("완료 처리");
    }

    @Override
    public OrderState cancel() {
        throw reject("취소");
    }

    @Override
    public boolean isFinished() {
        return false;
    }

    private InvalidOrderStateException reject(String action) {
        return new InvalidOrderStateException("'" + getName() + "' 상태의 주문은 " + action + "할 수 없습니다.");
    }

    @Override
    public String toString() {
        return getName();
    }
}
