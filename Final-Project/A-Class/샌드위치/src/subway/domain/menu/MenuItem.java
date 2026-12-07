package subway.domain.menu;

import java.io.Serializable;
import java.util.List;

/**
 * 장바구니에 담을 수 있는 모든 상품의 규약 (추상성).
 * 장바구니와 주문은 단품 샌드위치인지, 세트인지, 음료인지 알 필요 없이
 * 이 인터페이스의 메소드만 호출한다 (다형성).
 */
public interface MenuItem extends Serializable {

    String getName();

    int getPrice();

    /** 영수증에 표시할 상세 내역 (선택 재료 등). 없으면 빈 목록. */
    default List<String> getDetailLines() {
        return List.of();
    }

    /** 매장 빌지에 표시할 줄. 기본은 상품 이름 한 줄이고, 상품마다 자기 서식으로 바꾼다. */
    default List<String> getTicketLines() {
        return List.of(getName());
    }

    /** 장바구니에 담기 전 상품이 완성되었는지 검사. 기본은 항상 유효. */
    default void validate() {
    }
}
