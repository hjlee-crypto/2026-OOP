package subway.domain.menu;

/**
 * 세트 구성품이 될 수 있는 사이드 (쿠키, 웨지감자, 칩).
 * 각 사이드는 자기가 어떤 세트에 들어가는지 스스로 안다.
 * 상속 단계: MenuItem ← SideItem ← SetSideItem ← Cookie / WedgePotato / Chips
 */
public abstract class SetSideItem extends SideItem {

    protected SetSideItem(String name, int price) {
        super(name, price);
    }

    public abstract SetType getSetType();
}
