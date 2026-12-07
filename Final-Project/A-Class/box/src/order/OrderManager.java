package order;

import cart.Cart;
import cart.CartItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 주문 생성, 주문 내역 조회, 주문 취소를 담당 */
public class OrderManager {
    private final List<Order> orders = new ArrayList<>();
    private int nextId = 1;

    /** 장바구니에서 재고가 부족한 첫 번째 항목. 모두 충분하면 null */
    public CartItem findOutOfStockItem(Cart cart) {
        for (CartItem cartItem : cart.getItems()) {
            if (!cartItem.getProduct().hasStock(cartItem.getQuantity())) {
                return cartItem;
            }
        }
        return null;
    }

    /**
     * 장바구니 상품을 주문한다.
     * 1) 장바구니가 비었거나 재고가 부족한 상품이 하나라도 있으면 아무것도 바꾸지 않고 null
     * 2) 재고를 차감한 뒤 주문을 만들고
     * 3) 장바구니를 비운다.
     */
    public Order placeOrder(Cart cart) {
        if (cart.isEmpty() || findOutOfStockItem(cart) != null) {
            return null;
        }

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            cartItem.getProduct().decreaseStock(cartItem.getQuantity());
            orderItems.add(new OrderItem(cartItem.getProduct(), cartItem.getQuantity()));
        }

        Order order = new Order(nextId, orderItems);
        nextId++;
        orders.add(order);
        cart.clear();
        return order;
    }

    /** 주문이 없거나 이미 취소된 주문이면 false */
    public boolean cancelOrder(int orderId) {
        Order order = findById(orderId);
        if (order == null) {
            return false;
        }
        return order.cancel();
    }

    /** 번호로 주문 찾기. 없으면 null */
    public Order findById(int orderId) {
        for (Order order : orders) {
            if (order.getId() == orderId) {
                return order;
            }
        }
        return null;
    }

    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(orders);
    }
}
