package domain.product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 상품 목록을 보관하고 찾아 주는 저장소. (DB 대신 메모리의 ArrayList 사용)
 *
 * 역할: 저장(add, register) / 삭제(remove) / 조회(find..., getById) 만 한다.
 * 상품 값 검사는 Product 쪽이 이미 하므로 여기서는 하지 않는다 (역할 분리).
 */
public class ProductRepository {

    // 상품 목록. private → 바깥에서 목록을 직접 건드리지 못하고 아래 메서드로만 다룸 (은닉성)
    private final List<Product> products = new ArrayList<>();

    // 생성할 때 시연용 상품을 몇 개 넣어 둠 (관리자·고객 화면 확인용)
    public ProductRepository() {
        addSampleProducts();
    }

    /** 상품을 추가한다. null이면 예외 */
    public void add(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("추가할 상품이 없습니다.");
        }
        products.add(product);
    }

    /**
     * [새로 추가] 상품 등록: 분류에 맞는 상품을 만들고(create) 저장(add)까지 한 번에 한다.
     * 콘솔은 이 메서드 하나만 부르면 되므로 add()를 빠뜨리는 실수가 없어진다.
     * 값이 잘못되면 create()·Product가 던진 IllegalArgumentException이 그대로 올라간다 (저장되지 않음).
     * @return 등록된 상품 (번호·표시가격을 바로 보여 줄 때 사용)
     */
    public Product register(ProductCategory category, String name, int originalPrice,
                            int discountRate, int stock, String storeName, String extra) {
        if (category == null) {
            throw new IllegalArgumentException("상품 분류를 선택해야 합니다.");
        }
        Product product = category.create(name, originalPrice, discountRate, stock, storeName, extra);
        add(product);
        return product;
    }

    /** id로 상품을 삭제한다. 지웠으면 true, 그런 id가 없으면 false */
    public boolean remove(int id) {
        Product target = findById(id);
        if (target == null) {
            return false;
        }
        return products.remove(target);
    }

    /** id로 상품 한 개를 찾는다. 없으면 null */
    public Product findById(int id) {
        for (Product p : products) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    /**
     * [새로 추가] id로 상품 한 개를 찾는다. 없으면 예외.
     * findById()와 달리 null을 돌려주지 않으므로, 콘솔은 null 검사 없이
     * 다른 오류와 똑같이 catch에서 메시지만 보여 주면 된다.
     */
    public Product getById(int id) {
        Product product = findById(id);
        if (product == null) {
            throw new IllegalArgumentException("그런 번호의 상품이 없습니다: " + id);
        }
        return product;
    }

    /** 전체 상품. 복사본(읽기 전용)을 돌려줘서 바깥에서 목록을 마음대로 못 바꾸게 함 */
    public List<Product> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(products));
    }

    /** 이름에 검색어가 들어 있는 상품 (대소문자 무시). 검색어가 비면 전체 */
    public List<Product> findByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String key = keyword.trim().toLowerCase();
        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(key)) {
                result.add(p);
            }
        }
        return result;
    }

    /** 분류별 조회. enum은 == 로 비교 */
    public List<Product> findByCategory(ProductCategory category) {
        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategory() == category) {
                result.add(p);
            }
        }
        return result;
    }

    /**
     * [새로 추가] 손님 화면용: 분류별로 "지금 살 수 있는" 상품만 고른다.
     * 재고가 0개이거나 유통기한이 지난 식품은 빠진다 (판단은 각 상품의 isSellable()이 함).
     */
    public List<Product> findSellableByCategory(ProductCategory category) {
        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategory() == category && p.isSellable()) {
                result.add(p);
            }
        }
        return result;
    }

    /** 매장(브랜드관) 이름으로 조회 */
    public List<Product> findByStore(String storeName) {
        List<Product> result = new ArrayList<>();
        if (storeName == null) {
            return result;
        }
        for (Product p : products) {
            if (p.getStoreName().equals(storeName.trim())) {
                result.add(p);
            }
        }
        return result;
    }

    /** 등록된 상품 개수 */
    public int size() {
        return products.size();
    }

    // 시연용 상품. 분류별 if 문 없이 category.create(...)로 만든다
    private void addSampleProducts() {
        String nextYear = java.time.LocalDate.now().plusYears(1).toString();   // 항상 유통기한이 안 지난 날짜
        add(ProductCategory.CLOTHING.create("면 티셔츠", 20000, 10, 30, "셔츠하우스", "M"));
        add(ProductCategory.CLOTHING.create("청바지", 50000, 20, 15, "셔츠하우스", "30"));
        add(ProductCategory.FOOD.create("우유 1L", 3000, 0, 100, "식품관", nextYear));
        add(ProductCategory.ELECTRONICS.create("무선 이어폰", 150000, 15, 10, "전자랜드관", "12"));
    }
}