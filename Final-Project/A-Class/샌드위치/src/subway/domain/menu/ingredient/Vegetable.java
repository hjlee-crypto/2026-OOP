package subway.domain.menu.ingredient;

public class Vegetable extends Ingredient {

    public Vegetable(String name) {
        super(name, 0);
    }

    @Override
    public IngredientType getType() {
        return IngredientType.VEGETABLE;
    }
}
