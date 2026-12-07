package subway.domain.menu;

public class Chips extends SetSideItem {

    public Chips(String name, int price) {
        super(name, price);
    }

    @Override
    public String getCategoryLabel() {
        return "칩";
    }

    @Override
    public SetType getSetType() {
        return SetType.CHIPS;
    }
}
