package subway.repository;

import subway.domain.order.Order;
import subway.domain.user.Customer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 메모리에 주문을 보관하는 저장소 구현. 고객·매장 화면이 공유하며, DataStore가 통째로 파일에 저장한다. */
public class MemoryOrderRepository implements OrderRepository, Serializable {

    private final List<Order> orders = new ArrayList<>();
    private int sequence = 0;

    @Override
    public int nextId() {
        return ++sequence;
    }

    @Override
    public void save(Order order) {
        orders.add(order);
    }

    @Override
    public Optional<Order> findById(int id) {
        return orders.stream().filter(o -> o.getId() == id).findFirst();
    }

    @Override
    public List<Order> findByCustomer(Customer customer) {
        return orders.stream().filter(o -> o.isOwnedBy(customer)).toList();
    }

    @Override
    public List<Order> findActive() {
        return orders.stream().filter(o -> !o.isFinished()).toList();
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(orders);
    }
}
