package subway.domain.menu;

public class Cookie extends SetSideItem {

    public Cookie(String name, int price) {
        super(name, price);
    }

    @Override
    public String getCategoryLabel() {
        return "쿠키";
    }

    @Override
    public SetType getSetType() {
        return SetType.COOKIE;
    }
}
