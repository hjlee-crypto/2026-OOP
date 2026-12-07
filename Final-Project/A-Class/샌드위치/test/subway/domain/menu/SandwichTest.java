package subway.domain.menu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import subway.Fixtures;
import subway.domain.menu.ingredient.IngredientType;
import subway.exception.InvalidCustomizationException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static subway.Fixtures.ingredient;

class SandwichTest {

    @Test
    @DisplayName("재료를 고르지 않으면 메뉴의 크기별 기본 가격")
    void basePrice() {
        assertEquals(7_500, Fixtures.emptySandwich("이탈리안 BMT", SandwichSize.CM15).getPrice());
        assertEquals(14_200, Fixtures.emptySandwich("이탈리안 BMT", SandwichSize.CM30).getPrice());
    }

    @Test
    @DisplayName("추가 토핑은 각자의 추가 요금만큼 가격이 오른다")
    void toppingAddsPrice() {
        Sandwich sandwich = Fixtures.bmtWithBread();
        sandwich.addIngredient(ingredient(IngredientType.TOPPING, "베이컨"));
        sandwich.addIngredient(ingredient(IngredientType.TOPPING, "아보카도"));
        assertEquals(7_500 + 1_600 + 1_500, sandwich.getPrice());
    }

    @Test
    @DisplayName("토핑은 최대 3개까지만 선택할 수 있다")
    void toppingLimit() {
        Sandwich sandwich = Fixtures.bmtWithBread();
        sandwich.addIngredient(ingredient(IngredientType.TOPPING, "에그마요"));
        sandwich.addIngredient(ingredient(IngredientType.TOPPING, "페퍼로니"));
        sandwich.addIngredient(ingredient(IngredientType.TOPPING, "아보카도"));
        assertThrows(InvalidCustomizationException.class,
                () -> sandwich.addIngredient(ingredient(IngredientType.TOPPING, "베이컨")));
    }

    @Test
    @DisplayName("같은 재료를 두 번 고를 수 없다")
    void duplicateIngredient() {
        Sandwich sandwich = Fixtures.bmtWithBread();
        sandwich.addIngredient(ingredient(IngredientType.SAUCE, "랜치"));
        assertThrows(InvalidCustomizationException.class,
                () -> sandwich.addIngredient(ingredient(IngredientType.SAUCE, "랜치")));
    }

    @Test
    @DisplayName("빵을 고르지 않으면 주문할 수 없다")
    void breadRequired() {
        Sandwich noBread = Fixtures.emptySandwich("에그마요", SandwichSize.CM15);
        Sandwich withBread = Fixtures.bmtWithBread();
        // validate()는 매개변수 있는 버전도 있어서, 메소드 참조(::) 대신 람다로 어떤 것인지 명확히 한다
        assertThrows(InvalidCustomizationException.class, () -> noBread.validate());
        assertDoesNotThrow(() -> withBread.validate());
    }

    @Test
    @DisplayName("빌지: 고르지 않은 야채는 '제외', 치즈·소스 미선택 문구, 단품 표시")
    void ticketLines() {
        Sandwich sandwich = Fixtures.bmtWithBread();
        for (String veg : List.of("양상추", "토마토", "양파", "피망", "오이", "피클")) {
            sandwich.addIngredient(ingredient(IngredientType.VEGETABLE, veg));
        }
        sandwich.setToasted(true);

        List<String> lines = sandwich.getTicketLines();

        assertEquals("이탈리안 BMT (15cm)", lines.get(0));
        assertTrue(lines.contains("빵 선택 : 화이트"));
        assertTrue(lines.contains("치즈 선택 : 치즈 제외"));
        assertTrue(lines.contains("토스팅 : 토스팅"));
        assertTrue(lines.contains("소스 선택 : 소스 선택안함"));
        assertTrue(lines.contains("야채 선택 : 올리브 제외 / 할라피뇨 제외"));
        assertEquals("세트 선택 : 단품", lines.get(lines.size() - 1));
    }

    @Test
    @DisplayName("빌지: 야채를 전부 고르면 '야채 전부', 하나도 안 고르면 '야채 전부 제외'")
    void ticketVegetableAllOrNone() {
        Sandwich none = Fixtures.bmtWithBread();
        assertTrue(none.getTicketLines().contains("야채 선택 : 야채 전부 제외"));

        Sandwich all = Fixtures.bmtWithBread();
        Fixtures.CATALOG.getIngredients(IngredientType.VEGETABLE).forEach(all::addIngredient);
        assertTrue(all.getTicketLines().contains("야채 선택 : 야채 전부"));
    }

    @Test
    @DisplayName("썹픽은 메뉴마다 다르다")
    void recommendations() {
        Sandwich bmt = Fixtures.bmtWithBread();
        assertTrue(bmt.isRecommended(ingredient(IngredientType.SAUCE, "랜치")));
        assertTrue(bmt.isRecommended(ingredient(IngredientType.SAUCE, "스위트 어니언")));
        assertFalse(bmt.isRecommended(ingredient(IngredientType.SAUCE, "마요네즈")));

        Sandwich jambon = Fixtures.emptySandwich("잠봉", SandwichSize.CM15);
        assertTrue(jambon.isRecommended(ingredient(IngredientType.SAUCE, "마요네즈")));
    }
}
