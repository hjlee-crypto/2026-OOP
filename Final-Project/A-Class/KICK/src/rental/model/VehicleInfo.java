package rental.model;

// 기기의 읽기 전용 정보 (조회 결과로 화면에 넘겨주는 값 묶음)
// 원본 Vehicle을 그대로 넘기면 화면에서 rent(), giveBack() 같은 메소드를
// 서비스 규칙 없이 직접 부를 수 있다. 그래서 값만 복사해서 넘긴다.
// 필드가 모두 final이고 바꾸는 메소드가 없어서, 받은 쪽이 원본 기기를 바꿀 방법이 없다.
public final class VehicleInfo {
    private final String id;
    private final String typeName;
    private final boolean rented;
    private final String summary;   // 목록에 보여줄 글 (기기마다 오버라이딩한 toString()의 결과)

    private VehicleInfo(String id, String typeName, boolean rented, String summary) {
        this.id = id;
        this.typeName = typeName;
        this.rented = rented;
        this.summary = summary;
    }

    // 지금 이 순간 기기 상태를 복사한다
    public static VehicleInfo from(Vehicle vehicle) {
        return new VehicleInfo(vehicle.getId(), vehicle.typeName(), vehicle.isRented(), vehicle.toString());
    }

    public String getId() {
        return id;
    }

    public String getTypeName() {
        return typeName;
    }

    public boolean isRented() {
        return rented;
    }

    @Override
    public String toString() {
        return summary;
    }
}
