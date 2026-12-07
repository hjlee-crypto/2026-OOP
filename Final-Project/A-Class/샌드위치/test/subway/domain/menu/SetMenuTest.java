package subway.domain.menu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import subway.Fixtures;
import subway.exception.InvalidCustomizationException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SetMenuTest {

    @Test
    @DisplayName("세트 가격 = 샌드위치 가격 + 세트 종류별 추가 요금")
    void setPrice() {
        Sandwich sandwich = Fixtures.bmtWithBread();
        SetMenu wedgeSet = new SetMenu(sandwich, Fixtures.drink("탄산음료 16oz"), Fixtures.setSide(SetType.WEDGE, "웨지감자"));
        assertEquals(7_500 + SetType.WEDGE.getUpcharge(), wedgeSet.getPrice());
        assertEquals("이탈리안 BMT (15cm) 웨지감자 세트", wedgeSet.getName());
    }

    @Test
    @DisplayName("캔 음료를 고르면 16oz 세트 가격에 100원이 더해지고, 절약 금액은 같다")
    void canDrinkSet() {
        SetMenu cup = new SetMenu(Fixtures.bmtWithBread(), Fixtures.drink("탄산음료 16oz"),
                Fixtures.setSide(SetType.COOKIE, "초코칩 쿠키"));
        SetMenu can = new SetMenu(Fixtures.bmtWithBread(), Fixtures.drink("코카콜라 355ml"),
                Fixtures.setSide(SetType.COOKIE, "초코칩 쿠키"));
        assertEquals(7_500 + 3_000, cup.getPrice());
        assertEquals(7_500 + 3_000 + 100, can.getPrice());
        assertEquals(700, cup.getSavedAmount()); // 2,100 + 1,600 - 3,000
        assertEquals(700, can.getSavedAmount()); // 2,200 + 1,600 - 3,100
    }

    @Test
    @DisplayName("세트는 단품과 같은 MenuItem으로 다뤄진다 (다형성)")
    void polymorphism() {
        Sandwich sandwich = Fixtures.bmtWithBread();
        MenuItem single = sandwich;
        MenuItem set = new SetMenu(sandwich, Fixtures.drink("탄산음료 16oz"), Fixtures.setSide(SetType.COOKIE, "초코칩 쿠키"));
        int total = List.of(single, set).stream().mapToInt(MenuItem::getPrice).sum();
        assertEquals(7_500 + 7_500 + SetType.COOKIE.getUpcharge(), total);
    }

    @Test
    @DisplayName("빌지 마지막 줄에 세트 종류와 구성품이 표시된다")
    void ticketSetLine() {
        SetMenu set = new SetMenu(Fixtures.bmtWithBread(), Fixtures.drink("탄산음료 16oz"),
                Fixtures.setSide(SetType.WEDGE, "웨지감자"));
        List<String> lines = set.getTicketLines();
        assertEquals("세트 선택 : 웨지감자 세트 (탄산음료 16oz / 웨지감자)", lines.get(lines.size() - 1));
    }

    @Test
    @DisplayName("빵이 없는 샌드위치로는 세트를 만들 수 없다")
    void invalidSandwich() {
        Sandwich noBread = Fixtures.emptySandwich("잠봉", SandwichSize.CM15);
        assertThrows(InvalidCustomizationException.class,
                () -> new SetMenu(noBread, Fixtures.drink("탄산음료 16oz"), Fixtures.setSide(SetType.CHIPS, "칩")));
    }
}
