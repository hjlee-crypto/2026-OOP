package subway.web;

import subway.domain.order.Cart;
import subway.domain.user.Customer;

/** 고객(회원·비회원) 세션. 장바구니는 접속한 동안만 유지된다. */
public class CustomerSession extends Session {

    private final Customer customer;
    private final Cart cart = new Cart();

    public CustomerSession(Customer customer) {
        this.customer = customer;
    }

    @Override
    public Customer getUser() {
        return customer;
    }

    @Override
    public String getRole() {
        return "customer";
    }

    @Override
    public CustomerSession asCustomer() {
        return this;
    }

    public Cart getCart() {
        return cart;
    }
}
