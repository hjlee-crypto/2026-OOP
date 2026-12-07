package subway.util;

/** 금액 표시 형식을 한 곳에서 관리하는 유틸리티 클래스 */
public final class Money {

    private Money() {
    }

    public static String format(int amount) {
        return String.format("%,d원", amount);
    }
}
