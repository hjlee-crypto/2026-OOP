package subway.domain.menu.ingredient;

public class Bread extends Ingredient {

    public Bread(String name) {
        super(name, 0);
    }

    @Override
    public IngredientType getType() {
        return IngredientType.BREAD;
    }
}
