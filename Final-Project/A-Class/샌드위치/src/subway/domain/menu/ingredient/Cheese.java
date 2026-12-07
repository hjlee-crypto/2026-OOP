package subway.domain.menu.ingredient;

public class Cheese extends Ingredient {

    public Cheese(String name) {
        super(name, 0);
    }

    @Override
    public IngredientType getType() {
        return IngredientType.CHEESE;
    }
}
