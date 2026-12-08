package airline.domain.passenger;

/** 승객 성별 (여권 표기 M/F) */
public enum Gender {
    MALE("남성", "M"),
    FEMALE("여성", "F");

    private final String displayName;
    private final String passportCode;

    /** 표시 이름과 여권 표기 코드를 지정해 성별 상수를 만든다. */
    Gender(String displayName, String passportCode) {
        this.displayName = displayName;
        this.passportCode = passportCode;
    }

    /** 화면에 표시할 성별 이름을 반환한다. */
    public String getDisplayName() {
        return displayName;
    }

    /** 여권·탑승권 표기 (M 또는 F) */
    public String getPassportCode() {
        return passportCode;
    }

    /** 콤보박스 표시용 성별 이름을 반환한다. */
    @Override
    public String toString() {
        return displayName;
    }
}
