package airline.domain.flight;

/** 취항 공항. 국내 공항끼리의 노선은 국내선, 그 외는 국제선이 된다. */
public enum Airport {
    GMP("서울/김포", true),
    ICN("서울/인천", true),
    CJU("제주", true),
    PUS("부산/김해", true),
    KWJ("광주", true),
    RSU("여수", true),
    USN("울산", true),
    NRT("도쿄/나리타", false),
    BKK("방콕/수완나품", false),
    CDG("파리/샤를드골", false),
    JFK("뉴욕/존 F. 케네디", false),
    LHR("런던/히스로", false),
    FCO("로마/피우미치노", false),
    TPE("타이베이/타오위안", false),
    MNL("마닐라/니노이 아키노", false),
    PVG("상하이/푸둥", false);

    private final String cityName;
    private final boolean inKorea;

    /** 도시 이름과 국내 공항 여부를 지정해 공항 상수를 만든다. */
    Airport(String cityName, boolean inKorea) {
        this.cityName = cityName;
        this.inKorea = inKorea;
    }

    /** 공항 코드(예: GMP)를 반환한다. enum 상수 이름이 곧 코드다. */
    public String getCode() {
        return name();
    }

    /** 도시 이름(예: 서울/김포)을 반환한다. */
    public String getCityName() {
        return cityName;
    }

    /** 국내 공항인지 확인한다. 국내선/국제선 판단(Route.isDomestic)에 쓴다. */
    public boolean isInKorea() {
        return inKorea;
    }

    /** 콤보박스 표시용 문자열을 반환한다. 예) 서울/김포 (GMP) */
    @Override
    public String toString() {
        return cityName + " (" + name() + ")";
    }
}
