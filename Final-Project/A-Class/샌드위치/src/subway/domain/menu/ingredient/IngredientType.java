package subway.domain.menu.ingredient;

/**
 * 커스터마이징 단계와 단계별 선택 규칙.
 * 선언 순서가 곧 주문 화면의 진행 순서이며,
 * 새 단계를 추가하려면 상수 하나와 Ingredient 하위 클래스 하나만 만들면 된다.
 * showsExcludedOnTicket이 true인 단계(야채)는 고객이 넣을 것을 고르고,
 * 매장 빌지에는 전체 중 고객이 고르지 않은 것을 "제외"로 표시한다.
 */
public enum IngredientType {
    BREAD("빵", true, 1, false, "-"),
    CHEESE("치즈", false, 1, false, "치즈 제외"),
    TOPPING("추가 토핑", false, 3, false, "추가 안 함"),
    VEGETABLE("야채", false, 8, true, "야채 전부 제외"),
    SAUCE("소스", false, 3, false, "소스 선택안함");

    private final String label;
    private final boolean required;
    private final int maxCount;
    private final boolean showsExcludedOnTicket;
    private final String noneLabel;

    IngredientType(String label, boolean required, int maxCount, boolean showsExcludedOnTicket, String noneLabel) {
        this.label = label;
        this.required = required;
        this.maxCount = maxCount;
        this.showsExcludedOnTicket = showsExcludedOnTicket;
        this.noneLabel = noneLabel;
    }

    public String getLabel() {
        return label;
    }

    public boolean isRequired() {
        return required;
    }

    public int getMaxCount() {
        return maxCount;
    }

    public boolean showsExcludedOnTicket() {
        return showsExcludedOnTicket;
    }

    /** 아무것도 선택하지 않았을 때 빌지에 표시할 문구 */
    public String getNoneLabel() {
        return noneLabel;
    }

    public String getRuleDescription() {
        return (required ? "필수" : "선택") + ", 최대 " + maxCount + "개";
    }
}
