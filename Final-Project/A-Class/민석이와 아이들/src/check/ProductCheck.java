package check;   // src/check 폴더에 맞춘 패키지

import domain.product.Product;
import domain.product.ProductCategory;   // 다른 패키지라 import 필요

/** 내 패키지(product)만으로 돌려 보는 확인용 main. 정상 케이스와 예외 케이스를 모두 확인 */
public class ProductCheck {

    public static void main(String[] args) {
        String shirtShop = "셔츠하우스";   // 테스트용 입점 브랜드관 이름

        // ---------- 1. 정상 생성 ----------
        System.out.println("=== [정상] 상품 만들기 ===");
        Product shirt = makeProduct("셔츠", 30000, 10, 5, shirtShop);  // 10% 할인 → 27000원
        printProduct(shirt);
        Product socks = makeProduct("양말", 5000, 0, 100, shirtShop);   // 할인 없음 → 5000원
        printProduct(socks);

        // ---------- 2. 잘못된 값으로 생성: 전부 "막힘"이 나와야 정상 ----------
        System.out.println();
        System.out.println("=== [예외] 잘못된 값은 막혀야 함 ===");
        tryMake("빈 이름",    "   ",  10000,   0,  1, shirtShop);
        tryMake("음수 원가",  "가방", -1000,   0,  1, shirtShop);
        tryMake("할인율 150", "가방", 10000, 150,  1, shirtShop);
        tryMake("음수 재고",  "가방", 10000,   0, -3, shirtShop);
        tryMake("매장 없음",  "가방", 10000,   0,  1, null);
        tryMake("매장 공백",  "가방", 10000,   0,  1, "   ");

        // ---------- 3. 번호표: 위에서 실패한 6개는 번호를 안 썼으니 3번이어야 함 ----------
        System.out.println();
        System.out.println("=== [정상] 실패한 상품은 번호를 안 써야 함 ===");
        Product pants = makeProduct("바지", 40000, 25, 2, shirtShop);
        printProduct(pants);

        // ---------- 4. 재고 증감 ----------
        System.out.println();
        System.out.println("=== [정상] 재고 줄이기/늘리기 ===");
        shirt.decreaseStock(2);
        System.out.println("셔츠 2개 판매 후 재고=" + shirt.getStock());
        shirt.increaseStock(4);
        System.out.println("셔츠 4개 입고 후 재고=" + shirt.getStock());
        shirt.decreaseStock(7);
        System.out.println("셔츠 7개 판매 후 재고=" + shirt.getStock() + ", 판매 가능=" + shirt.isSellable());

        // ---------- 5. 재고 규칙 위반: 전부 "막힘"이 나와야 정상 ----------
        System.out.println();
        System.out.println("=== [예외] 재고 규칙 ===");
        try {
            socks.decreaseStock(101);   // 재고 100개인데 101개
            System.out.println("[재고 초과] FAIL: 예외가 안 났음");
        } catch (IllegalStateException e) {
            System.out.println("[재고 초과] OK 막힘 -> " + e.getMessage());
        }
        try {
            socks.decreaseStock(0);
            System.out.println("[0개 판매] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[0개 판매] OK 막힘 -> " + e.getMessage());
        }
        try {
            socks.increaseStock(-5);
            System.out.println("[음수 입고] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[음수 입고] OK 막힘 -> " + e.getMessage());
        }

        // ---------- 6. 기타 공통 기능 ----------
        System.out.println();
        System.out.println("=== [정상] 기타 기능 ===");
        System.out.println("toString: " + socks);
    }

    // Product는 abstract라 직접 new 못 함 → 이름 없는 임시 자식 클래스를 즉석에서 만들어 테스트
    // (진짜 자식인 ClothingProduct 등은 6번부터 만듦)
    // 공통 기능만 확인하므로 분류는 의류로 고정 (그래서 출력되는 테스트 상품도 셔츠·양말·바지처럼 옷으로 맞춤)
    private static Product makeProduct(String name, int price, int rate, int stock, String storeName) {
        return new Product(name, price, rate, stock, storeName, ProductCategory.CLOTHING) {
            public String getDetailInfo()   { return "없음"; }   // 분류 이름·배송비는 enum에서 나오므로 구현 불필요
        };
    }

    // 예외가 "나야" 성공인 테스트
    private static void tryMake(String label, String name, int price, int rate, int stock, String storeName) {
        try {
            makeProduct(name, price, rate, stock, storeName);
            System.out.println("[" + label + "] FAIL: 예외가 안 났음 (코드 확인 필요)");
        } catch (IllegalArgumentException e) {
            System.out.println("[" + label + "] OK 막힘 -> " + e.getMessage());
        }
    }

    private static void printProduct(Product p) {
        System.out.println("id=" + p.getId()
                + ", 이름=" + p.getName()
                + ", 표시가격=" + p.getDisplayPrice()
                + ", 재고=" + p.getStock()
                + ", 매장=" + p.getStoreName());
    }
}