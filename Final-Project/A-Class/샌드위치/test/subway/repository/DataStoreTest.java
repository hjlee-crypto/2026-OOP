package subway.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import subway.Fixtures;
import subway.domain.discount.Coupon;
import subway.domain.order.Cart;
import subway.domain.order.DiningOption;
import subway.domain.order.Order;
import subway.domain.payment.MobilePayment;
import subway.domain.user.Customer;
import subway.exception.DataStoreException;
import subway.service.MemberService;
import subway.service.OrderService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataStoreTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("저장한 회원·쿠폰·잔액·주문을 그대로 불러온다")
    void saveAndLoad() {
        MemoryUserRepository users = new MemoryUserRepository();
        MemoryOrderRepository orders = new MemoryOrderRepository();
        Customer customer = new MemberService(users).signUp("park", "박고객");
        Coupon coupon = customer.getUsableCoupons().get(0);
        MobilePayment pay = (MobilePayment) customer.getPaymentMethods().get(1);

        Cart cart = new Cart();
        cart.add(Fixtures.bmtWithBread());
        new OrderService(orders).placeOrder(customer, cart, DiningOption.DINE_IN, coupon, 0, pay);

        DataStore store = new DataStore(tempDir.resolve("data.dat"));
        store.save(users, orders);
        DataStore.Snapshot loaded = store.load().orElseThrow();

        Customer loadedCustomer = (Customer) loaded.users().findById("park").orElseThrow();
        Order loadedOrder = loaded.orders().findById(1).orElseThrow();
        assertTrue(loadedCustomer.getUsableCoupons().isEmpty());
        assertEquals(pay.getBalance(),
                ((MobilePayment) loadedCustomer.getPaymentMethods().get(1)).getBalance());
        assertEquals("접수", loadedOrder.getStateName());
        // 불러온 뒤에도 주문의 고객과 저장소의 고객이 같은 객체여야 '내 주문'이 조회된다
        assertTrue(loadedOrder.isOwnedBy(loadedCustomer));
        assertEquals(2, loaded.orders().nextId());
    }

    @Test
    @DisplayName("저장 파일이 없으면 빈 값을 돌려준다")
    void noFile() {
        assertTrue(new DataStore(tempDir.resolve("none.dat")).load().isEmpty());
    }

    @Test
    @DisplayName("파일이 깨져 있으면 DataStoreException")
    void corruptedFile() throws IOException {
        Path file = tempDir.resolve("broken.dat");
        Files.writeString(file, "not a snapshot");
        assertThrows(DataStoreException.class, () -> new DataStore(file).load());
    }
}
