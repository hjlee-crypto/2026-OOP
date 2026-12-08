import java.util.*;

final class ProductDB {
    private final Map<Integer, Product> products = new LinkedHashMap<>();
    private int nextId = 1;

    Product add(String seller, String name, int price, int stock) {
        Product product = new Product(nextId, seller, name, price, stock);
        products.put(nextId++, product);
        return product;
    }
    List<Product> search(String keyword, boolean activeOnly) {
        String query = keyword.toLowerCase(Locale.ROOT);
        return products.values().stream()
                .filter(product -> !activeOnly || product.getSale())
                .filter(product -> product.getName().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }
    List<Product> bySeller(String id) {
        return products.values().stream().filter(product -> product.getSellerId().equals(id)).toList();
    }
    Product find(int id) {
        Product product = products.get(id);
        if (product == null) throw new IllegalArgumentException("상품 번호를 확인하세요.");
        return product;
    }

    Product ownedBy(int id, String seller) {
        Product product = products.get(id);
        if (product == null || !product.getSellerId().equals(seller))
            throw new IllegalArgumentException("본인이 등록한 상품을 선택하세요.");
        return product;
    }
}
