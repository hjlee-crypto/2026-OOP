package subway.domain.menu;

public enum SandwichSize {
    CM15("15cm"),
    CM30("30cm");

    private final String label;

    SandwichSize(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
