package subway.domain.menu.ingredient;

public class Sauce extends Ingredient {

    public Sauce(String name) {
        super(name, 0);
    }

    @Override
    public IngredientType getType() {
        return IngredientType.SAUCE;
    }
}
