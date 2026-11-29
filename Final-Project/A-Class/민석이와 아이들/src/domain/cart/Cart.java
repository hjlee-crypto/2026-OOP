package domain.cart;

import domain.product.Product;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 사용자의 장바구니 상태를 관리하는 핵심 도메인 클래스.
 * 콘솔 출력(UI)과 결제 승인(Pay) 로직을 분리하여 데이터 관리와 검증만 전담한다.
 */
public class Cart {

    // Key: 상품 고유 ID(product.getId()), Value: CartItem (담은 순서 유지를 위해 LinkedHashMap 사용)
    private final Map<Integer, CartItem> items = new LinkedHashMap<>();

    /** 1. 장바구니에 상품 담기 (이미 담긴 상품이면 수량 누적) */
    public void addItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("존재하지 않는 상품입니다.");
        }

        int productId = product.getId();
        if (items.containsKey(productId)) {
            items.get(productId).addQuantity(quantity);
        } else {
            items.put(productId, new CartItem(product, quantity));
        }
    }

    /** 2. 특정 상품의 수량 변경 (0 이하 입력 시 장바구니에서 삭제) */
    public void updateQuantity(int productId, int newQuantity) {
        CartItem item = getItemOrThrow(productId);
        if (newQuantity <= 0) {
            items.remove(productId);
        } else {
            item.setQuantity(newQuantity);
        }
    }

    /** 3. 특정 상품 장바구니에서 제거 */
    public void removeItem(int productId) {
        if (items.remove(productId) == null) {
            throw new IllegalArgumentException("장바구니에 해당 상품(ID: " + productId + ")이 없습니다.");
        }
    }

    /** 4. 장바구니 전체 비우기 */
    public void clear() {
        items.clear();
    }

    /** 5. 상품 ID로 장바구니 항목 단건 조회 (없으면 null) */
    public CartItem findByProductId(int productId) {
        return items.get(productId);
    }

    /** 6. 장바구니 전체 목록 반환 (UI 출력 및 결제 내역 생성용 읽기 전용 리스트) */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    /** 7. 장바구니가 비어있는지 확인 */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** 8. 담긴 상품 종류 수 (예: 티셔츠 2개 + 우유 1개 → 2종류) */
    public int getItemKindCount() {
        return items.size();
    }

    /** 9. 담긴 상품 총 개수 (예: 티셔츠 2개 + 우유 1개 → 3개) */
    public int getTotalQuantity() {
        int sum = 0;
        for (CartItem item : items.values()) {
            sum += item.getQuantity();
        }
        return sum;
    }

    /** 10. 순수 상품 금액 합계 (배송비 제외) */
    public int getTotalProductPrice() {
        int total = 0;
        for (CartItem item : items.values()) {
            total += item.getSubtotalPrice();
        }
        return total;
    }

    /** 11. 총 배송비 합계 (장바구니가 비어있으면 0원) */
    public int getTotalShippingFee() {
        if (isEmpty()) {
            return 0;
        }
        int totalFee = 0;
        for (CartItem item : items.values()) {
            totalFee += item.getShippingFee();
        }
        return totalFee;
    }

    /** 12. 최종 결제 예정 금액 (상품 금액 합계 + 총 배송비) */
    public int getFinalPrice() {
        return getTotalProductPrice() + getTotalShippingFee();
    }

    /**
     * 13. 결제 진행 전 최종 상태 검증 (결제 모듈에서 금액 청구 직전에 호출).
     * 장바구니에 담아둔 사이 품절되거나 유통기한이 지난 상품이 있는지 일괄 검사한다.
     */
    public void validateForCheckout() {
        if (isEmpty()) {
            throw new IllegalStateException("장바구니가 비어 있어 주문할 수 없습니다.");
        }
        for (CartItem item : items.values()) {
            Product p = item.getProduct();
            if (!p.isSellable()) {
                throw new IllegalStateException("판매 중지 또는 판매 불가 상품이 포함되어 있습니다: " + p.getName());
            }
            if (item.getQuantity() > p.getStock()) {
                throw new IllegalStateException(
                        "재고가 부족한 상품이 있습니다: " + p.getName()
                                + " (현재 재고 " + p.getStock() + "개, 주문 수량 " + item.getQuantity() + "개)"
                );
            }
        }
    }

    /**
     * 14. 결제 승인 완료 후 재고 일괄 차감 및 장바구니 비우기.
     * 반드시 모든 상품의 검증을 먼저 끝낸 뒤 재고를 차감하여 데이터 불일치를 방지한다.
     */
    public void completeCheckout() {
        validateForCheckout();

        for (CartItem item : items.values()) {
            item.getProduct().decreaseStock(item.getQuantity());
        }
        clear();
    }

    private CartItem getItemOrThrow(int productId) {
        CartItem item = items.get(productId);
        if (item == null) {
            throw new IllegalArgumentException("장바구니에 해당 상품(ID: " + productId + ")이 없습니다.");
        }
        return item;
    }
}