package subway.domain.menu.ingredient;

/** 추가 토핑은 반드시 추가 요금이 있는 재료 */
public class Topping extends Ingredient {

    public Topping(String name, int extraPrice) {
        super(name, extraPrice);
        if (extraPrice <= 0) {
            throw new IllegalArgumentException("추가 토핑은 추가 요금이 있어야 합니다.");
        }
    }

    @Override
    public IngredientType getType() {
        return IngredientType.TOPPING;
    }
}
