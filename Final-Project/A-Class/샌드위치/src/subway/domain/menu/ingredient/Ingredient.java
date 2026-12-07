package subway.domain.menu.ingredient;

import subway.util.Money;

import java.io.Serializable;

/**
 * 모든 재료의 공통 부모 (추상성 + 상속).
 * 재료는 자기 이름, 추가 요금, 어느 단계에 속하는지를 스스로 안다.
 * 필드는 private final로 두어 생성 후 가격이 바뀌지 않도록 보호한다 (은닉성).
 */
public abstract class Ingredient implements Serializable {

    private final String name;
    private final int extraPrice;

    protected Ingredient(String name, int extraPrice) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("재료 이름은 비어 있을 수 없습니다.");
        }
        if (extraPrice < 0) {
            throw new IllegalArgumentException("추가 요금은 음수일 수 없습니다.");
        }
        this.name = name;
        this.extraPrice = extraPrice;
    }

    /** 이 재료가 속한 커스터마이징 단계. 하위 클래스가 반드시 구현한다. */
    public abstract IngredientType getType();

    public String getName() {
        return name;
    }

    public int getExtraPrice() {
        return extraPrice;
    }

    @Override
    public String toString() {
        return extraPrice > 0 ? name + " (+" + Money.format(extraPrice) + ")" : name;
    }
}
