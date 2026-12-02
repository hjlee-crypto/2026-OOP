package check;   // src/check 폴더에 맞춘 패키지

import domain.product.Product;
import domain.product.ProductCategory;
import domain.product.ProductRepository;
import java.util.List;

/** [9·10번] ProductCategory.create()와 ProductRepository를 확인하는 main */
public class RepositoryCheck {

    public static void main(String[] args) {

        // ---------- 1. create(): 분류마다 알맞은 상품이 만들어지는지 ----------
        System.out.println("=== [정상] category.create() ===");
        Product shirt = ProductCategory.CLOTHING.create("셔츠", 30000, 10, 5, "셔츠하우스", "L");
        Product bread = ProductCategory.FOOD.create("빵", 4000, 0, 5, "식품관", "2099-12-31");
        Product phone = ProductCategory.ELECTRONICS.create("폰", 900000, 0, 2, "전자랜드관", "24");
        for (Product p : new Product[]{shirt, bread, phone}) {
            System.out.println(p + " / " + p.getDetailInfo() + " / 배송비=" + p.getShippingFee());
        }
        System.out.println("추가 입력칸 이름: " + ProductCategory.CLOTHING.getExtraLabel() + ", "
                + ProductCategory.FOOD.getExtraLabel() + ", " + ProductCategory.ELECTRONICS.getExtraLabel());

        // ---------- 2. create() 예외: 전부 "막힘"이 나와야 정상 ----------
        System.out.println();
        System.out.println("=== [예외] create()에 잘못된 값 ===");
        tryCreate("의류 사이즈 공백", ProductCategory.CLOTHING, "  ");
        tryCreate("식품 날짜 형식 오류", ProductCategory.FOOD, "내일");
        tryCreate("식품 날짜 null", ProductCategory.FOOD, null);
        tryCreate("전자 보증 글자", ProductCategory.ELECTRONICS, "열두달");
        tryCreate("전자 보증 음수", ProductCategory.ELECTRONICS, "-3");

        // ---------- 3. Repository 조회 ----------
        System.out.println();
        System.out.println("=== [정상] ProductRepository ===");
        ProductRepository repo = new ProductRepository();
        System.out.println("시연 상품 수=" + repo.size());
        print("전체", repo.findAll());
        print("검색 '티'", repo.findByKeyword("티"));
        print("분류 식품", repo.findByCategory(ProductCategory.FOOD));
        print("매장 셔츠하우스", repo.findByStore("셔츠하우스"));
        print("검색 결과 없음", repo.findByKeyword("없는상품"));

        // ---------- 4. 추가·삭제 ----------
        System.out.println();
        System.out.println("=== [정상] 추가·삭제 ===");
        repo.add(shirt);
        System.out.println("추가 후 수=" + repo.size() + ", findById 확인=" + repo.findById(shirt.getId()));
        System.out.println("삭제 결과=" + repo.remove(shirt.getId()) + ", 수=" + repo.size());
        System.out.println("없는 id 삭제 결과=" + repo.remove(9999) + " (false가 정상)");

        // ---------- 5. 예외·보호 ----------
        System.out.println();
        System.out.println("=== [예외] 보호 확인 ===");
        try {
            repo.add(null);
            System.out.println("[null 추가] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[null 추가] OK 막힘 -> " + e.getMessage());
        }
        try {
            repo.findAll().clear();   // 복사본이라 바깥에서 못 지움
            System.out.println("[목록 직접 수정] FAIL: 예외가 안 났음");
        } catch (UnsupportedOperationException e) {
            System.out.println("[목록 직접 수정] OK 막힘 (읽기 전용 목록)");
        }
    }

    private static void tryCreate(String label, ProductCategory category, String extra) {
        try {
            category.create("테스트", 10000, 0, 1, "테스트관", extra);
            System.out.println("[" + label + "] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[" + label + "] OK 막힘 -> " + e.getMessage());
        }
    }

    private static void print(String label, List<Product> list) {
        System.out.println("- " + label + " (" + list.size() + "개)");
        for (Product p : list) {
            System.out.println("    " + p.getId() + "번 " + p);
        }
    }
}
