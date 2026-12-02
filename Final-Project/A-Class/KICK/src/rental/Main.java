package rental;

import rental.model.VehicleFactory;
import rental.service.RentalService;
import rental.ui.ConsoleUI;

// 프로그램 시작점: 시연용 기본 데이터를 넣고 콘솔 화면을 실행한다
// 회원·기기 객체는 서비스가 만들고 보관한다 (Main도 원본을 들고 있지 않는다)
public class Main {
    public static void main(String[] args) {
        RentalService service = new RentalService();

        service.registerMember("M1", "정재부");
        service.registerMember("M2", "오찬영");

        service.registerVehicle(VehicleFactory.BICYCLE, "B-01", 0);            // 일반자전거는 배터리 값을 쓰지 않는다
        service.registerVehicle(VehicleFactory.ELECTRIC_BICYCLE, "E-01", 80);
        service.registerVehicle(VehicleFactory.KICKBOARD, "K-01", 60);
        service.registerVehicle(VehicleFactory.KICKBOARD, "K-02", 15);   // 배터리 부족 시연용

        new ConsoleUI(service).run();
    }
}
