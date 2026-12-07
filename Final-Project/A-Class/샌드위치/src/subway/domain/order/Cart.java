package subway.domain.order;

import subway.domain.menu.MenuItem;
import subway.exception.OrderException;

import java.util.ArrayList;
import java.util.List;

/** 장바구니. 담긴 상품의 종류를 구분하지 않고 MenuItem으로만 다룬다. */
public class Cart {

    private final List<MenuItem> items = new ArrayList<>();

    public void add(MenuItem item) {
        item.validate(); // 미완성 샌드위치는 여기서 거절 (각 상품이 스스로 검사)
        items.add(item);
    }

    public MenuItem remove(int index) {
        if (index < 0 || index >= items.size()) {
            throw new OrderException("장바구니에 " + (index + 1) + "번 상품이 없습니다.");
        }
        return items.remove(index);
    }

    public int getTotalPrice() {
        return items.stream().mapToInt(MenuItem::getPrice).sum();
    }

    public List<MenuItem> getItems() {
        return List.copyOf(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    public void clear() {
        items.clear();
    }
}
