package product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 상품 목록(ArrayList)을 관리하는 클래스: 등록, 조회, 수정, 삭제.
 * 실패하면 null 또는 false를 돌려주고, 메시지 출력은 Main이 한다.
 */
public class ProductManager {
    private final List<Product> products = new ArrayList<>();
    private int nextId = 1; // 다음에 등록될 상품 번호

    /** 이름이 비어 있지 않고, 가격 1원 이상, 재고 0개 이상인지 */
    public boolean isValidProductInfo(String name, int price, int stock) {
        return name != null && !name.isBlank() && price > 0 && stock >= 0;
    }

    /** 등록 성공 시 만든 상품, 입력값이 잘못되면 null */
    public Product addNormalProduct(String name, int price, int stock) {
        if (!isValidProductInfo(name, price, stock)) {
            return null;
        }
        Product product = new NormalProduct(nextId, name.trim(), price, stock);
        products.add(product);
        nextId++;
        return product;
    }

    /** 등록 성공 시 만든 상품, 입력값이나 할인율이 잘못되면 null */
    public Product addDiscountProduct(String name, int price, int stock, int discountRate) {
        if (!isValidProductInfo(name, price, stock)) {
            return null;
        }
        if (discountRate < DiscountProduct.MIN_RATE || discountRate > DiscountProduct.MAX_RATE) {
            return null;
        }
        Product product = new DiscountProduct(nextId, name.trim(), price, stock, discountRate);
        products.add(product);
        nextId++;
        return product;
    }

    /** 번호로 상품 찾기. 없으면 null */
    public Product findById(int id) {
        for (Product product : products) {
            if (product.getId() == id) {
                return product;
            }
        }
        return null;
    }

    /** 외부에서 목록을 마음대로 바꾸지 못하도록 읽기 전용으로 돌려준다 (은닉성) */
    public List<Product> getAllProducts() {
        return Collections.unmodifiableList(products);
    }

    public boolean isEmpty() {
        return products.isEmpty();
    }

    /** 상품이 없거나 새 값이 잘못되면 아무것도 바꾸지 않고 false */
    public boolean updateProduct(int id, String newName, int newPrice, int newStock) {
        Product product = findById(id);
        if (product == null || !isValidProductInfo(newName, newPrice, newStock)) {
            return false;
        }
        product.setName(newName);
        product.setPrice(newPrice);
        product.setStock(newStock);
        return true;
    }

    /** 삭제한 상품을 돌려준다. 없으면 null */
    public Product removeProduct(int id) {
        Product product = findById(id);
        if (product != null) {
            products.remove(product);
        }
        return product;
    }
}
