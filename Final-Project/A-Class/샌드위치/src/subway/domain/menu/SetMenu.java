package subway.domain.menu;

import subway.util.Money;

import java.util.ArrayList;
import java.util.List;

/**
 * 샌드위치 + 음료 + 사이드(쿠키/웨지감자/칩) 세트.
 * 세트 역시 MenuItem이므로 장바구니는 단품과 똑같이 다룬다 (다형성).
 * 어떤 세트인지, 추가 요금이 얼마인지는 사이드 객체가 알고 있다 (객체 간 협력).
 */
public class SetMenu implements MenuItem {

    private final Sandwich sandwich;
    private final Drink drink;
    private final SetSideItem side;

    public SetMenu(Sandwich sandwich, Drink drink, SetSideItem side) {
        sandwich.validate();
        this.sandwich = sandwich;
        this.drink = drink;
        this.side = side;
    }

    public SetType getSetType() {
        return side.getSetType();
    }

    @Override
    public String getName() {
        return sandwich.getName() + " " + getSetType().getLabel();
    }

    @Override
    public int getPrice() {
        return sandwich.getPrice() + getSetUpcharge();
    }

    /** 세트 추가 요금 = 세트 종류별 요금(16oz 음료 기준) + 캔 음료 추가 금액 */
    public int getSetUpcharge() {
        return getSetType().getUpcharge() + drink.getSetExtra();
    }

    /** 음료와 사이드를 단품으로 샀을 때보다 아낀 금액 */
    public int getSavedAmount() {
        return drink.getPrice() + side.getPrice() - getSetUpcharge();
    }

    @Override
    public List<String> getDetailLines() {
        List<String> lines = new ArrayList<>(sandwich.getDetailLines());
        lines.add("세트 음료: " + drink.getName() + (drink.getSetExtra() > 0 ? " (+" + Money.format(drink.getSetExtra()) + ")" : ""));
        lines.add("세트 사이드: " + side.getName());
        if (getSavedAmount() > 0) {
            lines.add("세트 할인: " + Money.format(getSavedAmount()) + " 절약");
        }
        return lines;
    }

    @Override
    public List<String> getTicketLines() {
        List<String> lines = sandwich.getTicketBody();
        lines.add("세트 선택 : " + getSetType().getLabel() + " (" + drink.getName() + " / " + side.getName() + ")");
        return lines;
    }

    @Override
    public void validate() {
        sandwich.validate();
    }
}
