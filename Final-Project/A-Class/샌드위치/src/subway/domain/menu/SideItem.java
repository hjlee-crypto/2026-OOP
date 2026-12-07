package subway.domain.menu;

import java.util.List;

/** 음료·쿠키처럼 커스터마이징 없이 고정 가격인 상품의 공통 부모 */
public abstract class SideItem implements MenuItem {

    private final String name;
    private final int price;

    protected SideItem(String name, int price) {
        if (price <= 0) {
            throw new IllegalArgumentException("가격은 0보다 커야 합니다: " + name);
        }
        this.name = name;
        this.price = price;
    }

    /** "음료", "쿠키" 등 분류 이름. 하위 클래스가 구현한다. */
    public abstract String getCategoryLabel();

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getPrice() {
        return price;
    }

    @Override
    public List<String> getTicketLines() {
        return List.of("[" + getCategoryLabel() + "] " + getName());
    }

    @Override
    public String toString() {
        return name;
    }
}
