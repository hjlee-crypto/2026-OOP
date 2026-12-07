package subway.domain.order;

/** 매장식사 / 포장 */
public enum DiningOption {
    DINE_IN("매장식사"),
    TAKE_OUT("포장");

    private final String label;

    DiningOption(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
