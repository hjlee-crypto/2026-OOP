package rental.service;

import rental.exception.NotFoundException;
import rental.exception.RentalException;
import rental.model.Chargeable;
import rental.model.Member;
import rental.model.MemberInfo;
import rental.model.Rental;
import rental.model.Vehicle;
import rental.model.VehicleFactory;
import rental.model.VehicleInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// 회원·기기를 보관하고 대여·반납·충전 흐름을 처리한다.
// 입력과 출력은 하지 않는다 (ConsoleUI가 담당).
//
// 원본 Member·Vehicle 객체는 이 클래스 밖으로 내보내지 않는다.
// 밖에는 읽기 전용 정보(MemberInfo, VehicleInfo)나 바뀌지 않는 Rental만 돌려준다.
// 그래서 상태를 바꾸는 길은 이 클래스의 메소드(규칙 검사 포함)뿐이다.
public class RentalService {
    public static final int MAX_MINUTES = 1440;     // 한 번에 최대 24시간 (요금 계산 int 범위 보호)

    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, Vehicle> vehicles = new LinkedHashMap<>();
    private final List<Rental> history = new ArrayList<>();

    // ---------- 등록 ----------
    // 객체는 서비스 안에서 만들고 보관한다 (밖에서 원본을 들고 있지 않도록)
    public MemberInfo registerMember(String id, String name) {
        Member member = new Member(id, name);   // 빈 번호·이름은 생성자가 거부
        if (members.containsKey(member.getId())) {
            throw new RentalException("이미 등록된 회원번호입니다: " + member.getId());
        }
        members.put(member.getId(), member);
        return MemberInfo.from(member);
    }

    // type: VehicleFactory의 종류 번호 ("1" 일반자전거, "2" 전기자전거, "3" 전동킥보드)
    public VehicleInfo registerVehicle(String type, String id, int battery) {
        Vehicle vehicle = VehicleFactory.create(type, id, battery);   // 어떤 클래스로 만들지는 팩토리가 정한다
        if (vehicles.containsKey(vehicle.getId())) {
            throw new RentalException("이미 등록된 기기번호입니다: " + vehicle.getId());
        }
        vehicles.put(vehicle.getId(), vehicle);
        return VehicleInfo.from(vehicle);
    }

    // ---------- 찾기 (서비스 안에서만 사용) ----------
    private Member findMember(String memberId) {
        Member member = members.get(memberId);
        if (member == null) {
            throw new NotFoundException("회원", memberId);
        }
        return member;
    }

    private Vehicle findVehicle(String vehicleId) {
        Vehicle vehicle = vehicles.get(vehicleId);
        if (vehicle == null) {
            throw new NotFoundException("기기", vehicleId);
        }
        return vehicle;
    }

    // ---------- 조회 (읽기 전용 정보로 돌려준다) ----------
    public List<MemberInfo> getMembers() {
        List<MemberInfo> list = new ArrayList<>();
        for (Member member : members.values()) {
            list.add(MemberInfo.from(member));
        }
        return list;
    }

    // 기기 번호 순으로 정렬한 목록
    public List<VehicleInfo> getVehicles() {
        List<Vehicle> sorted = new ArrayList<>(vehicles.values());
        sorted.sort(Comparator.comparing(Vehicle::getId));
        List<VehicleInfo> list = new ArrayList<>();
        for (Vehicle vehicle : sorted) {
            list.add(VehicleInfo.from(vehicle));   // 목록 글은 기기마다 오버라이딩한 toString()이 만든다
        }
        return list;
    }

    // Rental은 만든 뒤 바뀌지 않는 객체라 그대로 보여줘도 안전하다. 목록 자체는 수정 불가로 감싼다.
    public List<Rental> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public int getTotalSales() {
        int total = 0;
        for (Rental rental : history) {
            total += rental.getFee();
        }
        return total;
    }

    // ---------- 대여·반납 ----------
    // 대여한 기기의 정보를 돌려준다 (화면이 결과를 출력할 때 원본을 다시 찾지 않도록)
    public VehicleInfo rent(String memberId, String vehicleId) {
        Member member = findMember(memberId);
        if (member.isRenting()) {
            throw new RentalException(member.getName() + "님은 이미 " + member.getCurrent().getId() + " 기기를 대여 중입니다.");
        }
        Vehicle vehicle = findVehicle(vehicleId);
        vehicle.rent();                 // 다형성: 전기 기기는 배터리 검사까지 실행된다
        member.startRental(vehicle);
        return VehicleInfo.from(vehicle);
    }

    public Rental giveBack(String memberId, int minutes) {
        if (minutes <= 0) {
            throw new RentalException("이용 시간은 1분 이상이어야 합니다.");
        }
        if (minutes > MAX_MINUTES) {
            throw new RentalException("이용 시간은 최대 " + MAX_MINUTES + "분입니다.");
        }
        Member member = findMember(memberId);
        if (!member.isRenting()) {
            throw new RentalException(member.getName() + "님은 대여 중인 기기가 없습니다.");
        }
        Vehicle vehicle = member.getCurrent();
        vehicle.giveBack(minutes);                  // 전기 기기는 배터리가 줄어든다
        member.endRental();
        int fee = vehicle.calculateFee(minutes);    // 다형성: 실제 기기의 요금표로 계산
        Rental rental = new Rental(member, vehicle, minutes, fee);
        history.add(rental);
        return rental;
    }

    // ---------- 충전 ----------
    // 대여 중이 아닌 충전 가능 기기를 모두 충전하고, 충전한 대수를 돌려준다
    public int chargeAll() {
        int count = 0;
        for (Vehicle vehicle : vehicles.values()) {
            if (vehicle instanceof Chargeable && !vehicle.isRented()) {
                Chargeable chargeable = (Chargeable) vehicle;
                if (chargeable.getBattery() < Chargeable.FULL_BATTERY) {
                    chargeable.charge();
                    count++;
                }
            }
        }
        return count;
    }
}
