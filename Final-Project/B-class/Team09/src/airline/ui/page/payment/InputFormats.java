package airline.ui.page.payment;

/**
 * 결제 입력칸의 자동 서식 규칙 (화면과 분리한 순수 계산 → 테스트하기 쉽다).
 *
 * 사용자가 무엇을 입력하든 "숫자만 남기고, 정해진 길이로 자르고, 보기 좋게 끊는다".
 *   카드번호  "4111-1111 1111111199" → "4111 1111 1111 1111"
 *   유효기간  "1229"                → "12/29"
 *   CVC 등    "12a3"                → "123"
 *
 * AutoFormatFilter가 입력칸에 글자가 들어올 때마다 이 메서드들을 호출한다.
 */
public final class InputFormats {

    /** 카드번호 최대 자릿수 */
    public static final int CARD_DIGITS = 16;

    /** 정적 메서드만 쓰는 클래스이므로 객체 생성을 막는다. */
    private InputFormats() {
    }

    /** 숫자만 남기고 최대 max자리까지 자른다. */
    public static String digits(String raw, int max) {
        String onlyDigits = raw == null ? "" : raw.replaceAll("[^0-9]", "");
        return onlyDigits.length() > max ? onlyDigits.substring(0, max) : onlyDigits;
    }

    /** 카드번호: 숫자 16자리까지, 4자리마다 띄어쓰기 */
    public static String cardNumber(String raw) {
        String d = digits(raw, CARD_DIGITS);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < d.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                sb.append(' ');
            }
            sb.append(d.charAt(i));
        }
        return sb.toString();
    }

    /**
     * 유효기간: 숫자 4자리까지, 3번째 숫자부터 앞에 "/"를 붙인다.
     * "12"까지는 "/"를 붙이지 않아야 지우기(Backspace)가 자연스럽다.
     */
    public static String expiry(String raw) {
        String d = digits(raw, 4);
        return d.length() <= 2 ? d : d.substring(0, 2) + "/" + d.substring(2);
    }
}
