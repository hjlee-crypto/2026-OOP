package subway.repository;

import subway.domain.order.Order;
import subway.domain.user.Customer;

import java.util.List;
import java.util.Optional;

/**
 * 주문 저장소 규약.
 *
 * [SOLID - D 개선] 개선 전에는 OrderService가 메모리 저장소 클래스(구체 클래스)에 직접 의존했다.
 * 이제 서비스는 이 인터페이스만 알고, 실제 저장 방식(메모리, 나중에 DB 등)은 바깥에서 골라 넣어 준다.
 */
public interface OrderRepository {

    /** 새 주문 번호 발급 */
    int nextId();

    void save(Order order);

    Optional<Order> findById(int id);

    List<Order> findByCustomer(Customer customer);

    /** 접수·제조 중처럼 아직 끝나지 않은 주문 */
    List<Order> findActive();

    List<Order> findAll();
}
