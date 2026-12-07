package subway.domain.order.state;

import java.io.Serializable;

/**
 * 주문 상태 규약 (State 패턴).
 * 각 상태 객체가 "이 상태에서 다음으로 갈 수 있는가"를 스스로 판단하므로,
 * Order에는 if (state == ...) 같은 분기문이 필요 없다.
 * 허용되지 않는 전이는 InvalidOrderStateException을 던진다.
 */
public interface OrderState extends Serializable {

    String getName();

    OrderState startPreparing();

    OrderState complete();

    OrderState cancel();

    /** 완료·취소처럼 더 이상 바뀌지 않는 상태인가 */
    boolean isFinished();
}
