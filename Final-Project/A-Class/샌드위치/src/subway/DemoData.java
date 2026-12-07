package subway;

import subway.domain.discount.Coupon;
import subway.domain.discount.FixedAmountCoupon;
import subway.domain.menu.Chips;
import subway.domain.menu.Cookie;
import subway.domain.menu.Drink;
import subway.domain.menu.MenuCatalog;
import subway.domain.menu.SandwichMenu;
import subway.domain.menu.WedgePotato;
import subway.domain.menu.ingredient.Bread;
import subway.domain.menu.ingredient.Cheese;
import subway.domain.menu.ingredient.IngredientType;
import subway.domain.menu.ingredient.Sauce;
import subway.domain.menu.ingredient.Topping;
import subway.domain.menu.ingredient.Vegetable;
import subway.domain.user.Member;
import subway.domain.user.StoreStaff;
import subway.domain.user.User;
import subway.service.MemberService;

import java.util.List;

/**
 * 시연용 데이터를 한곳에 모은 클래스: 메뉴판(메뉴·재료·가격·썹픽)과 테스트 계정.
 *
 * [SOLID - S 개선] 개선 전에는 메뉴 데이터가 MenuCatalog 안에, 테스트 계정이 AppContext 안에 섞여 있어서
 * 가격 하나를 바꾸려 해도 메뉴판 관리 클래스나 앱 조립 클래스를 고쳐야 했다.
 * 이제 "무엇을 얼마에 파는가"가 바뀌면 이 파일만 고치면 된다.
 */
public final class DemoData {

    private DemoData() {
    }

    /** 메뉴판: 샌드위치·재료·썹픽·사이드와 가격 (가격은 서브웨이 매장 판매가 기준) */
    public static MenuCatalog menu() {
        MenuCatalog c = new MenuCatalog();

        // 썹픽 (메뉴별 추천 재료)
        c.addSandwichMenu(new SandwichMenu("이탈리안 BMT", List.of("살라미", "페퍼로니", "잠봉"), 7_500, 14_200)
                .recommend(IngredientType.BREAD, "파마산 오레가노")
                .recommend(IngredientType.CHEESE, "슈레드 치즈")
                .recommend(IngredientType.VEGETABLE, "양상추", "토마토", "양파", "피망", "오이", "피클", "올리브", "할라피뇨")
                .recommend(IngredientType.SAUCE, "랜치", "스위트 어니언"));
        c.addSandwichMenu(new SandwichMenu("서브웨이 클럽", List.of("치킨 슬라이스", "잠봉", "베이컨"), 7_800, 14_100)
                .recommend(IngredientType.BREAD, "플랫브레드")
                .recommend(IngredientType.CHEESE, "슈레드 치즈")
                .recommend(IngredientType.VEGETABLE, "양상추", "토마토", "양파", "피망", "올리브")
                .recommend(IngredientType.SAUCE, "랜치", "홀스래디쉬"));
        c.addSandwichMenu(new SandwichMenu("에그마요", List.of("에그마요"), 6_200, 11_800)
                .recommend(IngredientType.BREAD, "플랫브레드")
                .recommend(IngredientType.CHEESE, "슈레드 치즈")
                .recommend(IngredientType.VEGETABLE, "양상추", "토마토", "양파", "피망", "오이")
                .recommend(IngredientType.SAUCE, "랜치", "스위트 칠리"));
        c.addSandwichMenu(new SandwichMenu("치킨베이컨 아보카도", List.of("치킨 슬라이스", "베이컨", "아보카도"), 8_500, 16_100)
                .recommend(IngredientType.BREAD, "파마산 오레가노")
                .recommend(IngredientType.CHEESE, "모차렐라 치즈")
                .recommend(IngredientType.VEGETABLE, "양상추", "토마토", "양파", "피망", "오이")
                .recommend(IngredientType.SAUCE, "마요네즈", "스위트 어니언"));
        c.addSandwichMenu(new SandwichMenu("잠봉", List.of("잠봉"), 7_400, 14_100)
                .recommend(IngredientType.BREAD, "화이트")
                .recommend(IngredientType.CHEESE, "아메리칸 치즈")
                .recommend(IngredientType.VEGETABLE, "양상추", "토마토", "양파", "피망", "오이", "올리브")
                .recommend(IngredientType.SAUCE, "마요네즈", "허니 머스타드"));

        for (String name : List.of("화이트", "위트", "파마산 오레가노", "허니오트", "플랫브레드")) {
            c.addIngredient(new Bread(name));
        }
        for (String name : List.of("아메리칸 치즈", "슈레드 치즈", "모차렐라 치즈")) {
            c.addIngredient(new Cheese(name));
        }
        // 추가 토핑 (Extras, 15cm·30cm 같은 가격)
        c.addIngredient(new Topping("에그마요", 2_200));
        c.addIngredient(new Topping("페퍼로니", 1_400));
        c.addIngredient(new Topping("아보카도", 1_500));
        c.addIngredient(new Topping("베이컨", 1_600));
        for (String name : List.of("양상추", "토마토", "양파", "피망", "오이", "피클", "올리브", "할라피뇨")) {
            c.addIngredient(new Vegetable(name));
        }
        for (String name : List.of("랜치", "스위트 칠리", "스위트 어니언", "홀스래디쉬", "마요네즈", "허니 머스타드")) {
            c.addIngredient(new Sauce(name));
        }

        // 음료: 16oz 컵 음료가 세트 기본, 캔은 세트 +100원
        c.addDrink(new Drink("탄산음료 16oz", 2_100));
        c.addDrink(new Drink("코카콜라 355ml", 2_200, true));
        c.addDrink(new Drink("코카콜라 제로 355ml", 2_200, true));
        c.addDrink(new Drink("스프라이트 355ml", 2_200, true));
        c.addDrink(new Drink("스프라이트 제로 355ml", 2_200, true));
        // 세트 사이드 (단품 가격)
        c.addSetSide(new Cookie("초코칩 쿠키", 1_600));
        c.addSetSide(new Cookie("더블 초코칩 쿠키", 1_600));
        c.addSetSide(new Cookie("화이트 마카다미아 쿠키", 1_600));
        c.addSetSide(new WedgePotato("웨지감자", 2_100));
        c.addSetSide(new Chips("칩", 1_600));
        c.validateRecommendations();
        return c;
    }

    /** 테스트 계정: 고객 kim·lee, 매장 staff */
    public static List<User> users() {
        Member kim = new Member("kim", "김서브", 0);
        kim.issueCoupon(MemberService.welcomeCoupon());
        MemberService.giveDefaultPaymentMethods(kim);

        Member lee = new Member("lee", "이샌드", 5_000);
        lee.issueCoupon(new Coupon(new FixedAmountCoupon("3,000원 할인 쿠폰 (1만원 이상 주문 시)", 3_000, 10_000)));
        lee.issueCoupon(MemberService.welcomeCoupon());
        MemberService.giveDefaultPaymentMethods(lee);

        return List.of(kim, lee, new StoreStaff("staff", "박매니저"));
    }
}
