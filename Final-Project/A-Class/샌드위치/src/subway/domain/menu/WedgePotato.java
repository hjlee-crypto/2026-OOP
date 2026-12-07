package subway.domain.menu;

public class WedgePotato extends SetSideItem {

    public WedgePotato(String name, int price) {
        super(name, price);
    }

    @Override
    public String getCategoryLabel() {
        return "웨지감자";
    }

    @Override
    public SetType getSetType() {
        return SetType.WEDGE;
    }
}
