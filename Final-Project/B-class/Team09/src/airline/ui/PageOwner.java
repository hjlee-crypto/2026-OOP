package airline.ui;

/**
 * 페이지 담당자. 오류 메시지와 개발 도구에서 "누구에게 물어봐야 하는지" 보여줄 때 사용한다.
 * 팀원 이름이 정해지면 memberName만 바꾸면 된다.
 */
public enum PageOwner {
    CORE("공용", "통합 담당"),
    A("A", "A 담당"),
    B("B", "B 담당"),
    C("C", "C 담당");

    private final String code;
    private final String memberName;

    /** 담당 코드와 담당자 이름으로 상수를 만든다. */
    PageOwner(String code, String memberName) {
        this.code = code;
        this.memberName = memberName;
    }

    /** 담당 코드(A/B/C)를 반환한다. */
    public String getCode() {
        return code;
    }

    /** 담당자 이름을 반환한다. 페이지 오류 창에 표시한다. */
    public String getMemberName() {
        return memberName;
    }
}
