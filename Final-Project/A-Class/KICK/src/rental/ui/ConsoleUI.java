package rental.ui;

import rental.exception.RentalException;
import rental.model.MemberInfo;
import rental.model.Rental;
import rental.model.VehicleFactory;
import rental.model.VehicleInfo;
import rental.service.RentalService;

import java.util.List;
import java.util.Scanner;

// 콘솔 입력과 출력만 담당한다. 업무 규칙은 RentalService와 model이 처리한다.
// 화면은 원본 Member·Vehicle을 받지 않는다. 서비스가 주는 읽기 전용 정보만 출력한다.
public class ConsoleUI {
    private final RentalService service;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(RentalService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("=== 공유 킥보드·자전거 대여 시스템 ===");
        while (true) {
            printMenu();
            String menu = readLine("선택> ");
            if (menu.equals("0")) {
                System.out.println("프로그램을 종료합니다.");
                return;
            }
            try {
                handle(menu);
            } catch (RentalException e) {           // 업무 오류: 메시지만 보여주고 계속 진행
                System.out.println("[오류] " + e.getMessage());
            } catch (IllegalArgumentException e) {  // 잘못된 값 (예: 배터리 150)
                System.out.println("[오류] " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1.기기 목록  2.회원 목록  3.대여  4.반납  5.이용 내역");
        System.out.println("6.전체 충전  7.회원 등록  8.기기 등록  0.종료");
    }

    private void handle(String menu) {
        switch (menu) {
            case "1": showVehicles(); break;
            case "2": showMembers(); break;
            case "3": rent(); break;
            case "4": giveBack(); break;
            case "5": showHistory(); break;
            case "6": chargeAll(); break;
            case "7": registerMember(); break;
            case "8": registerVehicle(); break;
            default: System.out.println("메뉴 번호를 다시 입력하세요.");
        }
    }

    private void showVehicles() {
        List<VehicleInfo> vehicles = service.getVehicles();
        System.out.println("--- 기기 목록 (" + vehicles.size() + "대) ---");
        for (VehicleInfo vehicle : vehicles) {
            System.out.println(vehicle);    // 글은 기기마다 오버라이딩한 toString()이 만든 것
        }
    }

    private void showMembers() {
        List<MemberInfo> members = service.getMembers();
        System.out.println("--- 회원 목록 (" + members.size() + "명) ---");
        for (MemberInfo member : members) {
            System.out.println(member);
        }
    }

    private void rent() {
        String memberId = readLine("회원번호> ");
        String vehicleId = readLine("기기번호> ");
        VehicleInfo vehicle = service.rent(memberId, vehicleId);   // 대여 결과를 정보로 받는다
        System.out.println("대여 완료: " + vehicle.getTypeName() + " " + vehicle.getId());
    }

    private void giveBack() {
        String memberId = readLine("회원번호> ");
        int minutes = readInt("이용 시간(분)> ");
        Rental rental = service.giveBack(memberId, minutes);
        System.out.println("반납 완료: " + rental);
    }

    private void showHistory() {
        List<Rental> history = service.getHistory();
        System.out.println("--- 이용 내역 (" + history.size() + "건) ---");
        for (Rental rental : history) {
            System.out.println(rental);
        }
        System.out.println("매출 합계: " + service.getTotalSales() + "원");
    }

    private void chargeAll() {
        int count = service.chargeAll();
        System.out.println(count + "대를 충전했습니다.");
    }

    private void registerMember() {
        String id = readLine("새 회원번호> ");
        String name = readLine("이름> ");
        MemberInfo member = service.registerMember(id, name);
        System.out.println("회원 등록 완료: " + member.getId() + " " + member.getName());
    }

    private void registerVehicle() {
        System.out.println("기기 종류: " + VehicleFactory.typeMenu());
        String type = readLine("종류> ");
        if (!VehicleFactory.isValidType(type)) {
            System.out.println("기기 종류를 다시 선택하세요.");
            return;
        }
        String id = readLine("새 기기번호> ");
        int battery = 0;
        if (VehicleFactory.needsBattery(type)) {
            battery = readInt("배터리(0~100)> ");
        }
        VehicleInfo vehicle = service.registerVehicle(type, id, battery);   // 객체 생성과 보관은 서비스가 한다
        System.out.println("기기 등록 완료: " + vehicle);
    }

    // ---------- 입력 도우미 ----------
    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {   // 입력이 끝나면(Ctrl+Z 등) 오류 없이 종료한다
            System.out.println();
            System.out.println("입력이 끝나 프로그램을 종료합니다.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    // 숫자가 입력될 때까지 다시 묻는다
    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("숫자로 입력하세요.");
            }
        }
    }
}
