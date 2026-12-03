package rental.model;

// 회원의 읽기 전용 정보 (조회 결과로 화면에 넘겨주는 값 묶음)
// 원본 Member를 넘기면 화면에서 startRental(), endRental()을 직접 불러
// 요금 계산·이용 기록 없이 반납 처리할 수 있다. 그래서 값만 복사해서 넘긴다.
public final class MemberInfo {
    private final String id;
    private final String name;
    private final String rentingVehicleId;  // 빌린 기기 번호 (없으면 null)
    private final String summary;           // 목록에 보여줄 글 (Member.toString()의 결과)

    private MemberInfo(String id, String name, String rentingVehicleId, String summary) {
        this.id = id;
        this.name = name;
        this.rentingVehicleId = rentingVehicleId;
        this.summary = summary;
    }

    // 지금 이 순간 회원 상태를 복사한다
    public static MemberInfo from(Member member) {
        String vehicleId = member.isRenting() ? member.getCurrent().getId() : null;
        return new MemberInfo(member.getId(), member.getName(), vehicleId, member.toString());
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isRenting() {
        return rentingVehicleId != null;
    }

    public String getRentingVehicleId() {
        return rentingVehicleId;
    }

    @Override
    public String toString() {
        return summary;
    }
}
