package cinema;

import cinema.policy.Adult;
import cinema.policy.AudienceType;
import cinema.policy.LateNightDiscount;
import cinema.policy.LunchDiscount;
import cinema.policy.MorningDiscount;
import cinema.policy.PriceCalculator;
import cinema.policy.Senior;
import cinema.policy.Student;
import cinema.policy.Youth;
import cinema.repository.CinemaData;
import cinema.repository.DataStore;
import cinema.repository.FileDataStore;
import cinema.repository.SampleData;
import cinema.service.CinemaService;
import cinema.service.ReservationService;
import cinema.service.SalesService;
import cinema.ui.MainFrame;
import cinema.ui.design.Theme;

import javax.swing.SwingUtilities;
import java.io.File;
import java.util.List;

/**
 * 프로그램 시작점.
 * 필요한 객체들을 만들어서 서로 연결(조립)하는 일만 한다.
 * 저장 방식이나 할인 정책을 바꾸고 싶으면 여기서 다른 객체를 넣어주면 된다.
 */
public class Main {

    // 저장 파일은 사용자 홈 폴더에 만든다.
    // (jar를 더블클릭하면 실행 위치가 쓰기 금지 폴더일 수 있어서, 항상 쓸 수 있는 홈 폴더를 사용)
    private static final String DATA_FILE =
            new File(System.getProperty("user.home"), "cinema-data.dat").getPath();

    public static void main(String[] args) {
        // 1. 저장된 데이터 불러오기 (없으면 예시 데이터로 시작)
        // [검토] 변수 타입은 DataStore(인터페이스), 실제 객체만 FileDataStore → 저장 방식 교체는 이 한 줄만 바꾸면 됨
        DataStore store = new FileDataStore(DATA_FILE);
        CinemaData data = store.load();
        if (data == null) {
            data = SampleData.create();
            store.save(data);
        }

        // 2. 요금 계산기 만들기 - 사용할 시간대 할인 정책을 목록으로 넣어준다.
        // [검토] 새 시간대 할인은 TimeDiscountPolicy를 구현한 클래스를 만들어 이 목록에 넣기만 하면 됨 (OCP)
        PriceCalculator calculator = new PriceCalculator(
                List.of(new MorningDiscount(), new LateNightDiscount(), new LunchDiscount()));

        // 3. 판매할 관객 유형 목록 - 새 유형은 여기에 한 줄만 추가하면 화면에 나타난다.
        // [검토] 이 목록이 MainFrame → ReservationPanel로 전달되어 인원 조절기가 유형 수만큼 자동으로 생김
        List<AudienceType> audienceTypes = List.of(
                new Adult(), new Youth(), new Senior(), new Student());

        // 4. 서비스 만들기
        // [검토] 세 서비스가 같은 data·store 객체를 공유 → 예매 탭에서 예약하면 매출 탭에도 바로 반영
        CinemaService cinemaService = new CinemaService(data, store);
        ReservationService reservationService = new ReservationService(data, store, calculator);
        SalesService salesService = new SalesService(data);

        // 5. 화면 디자인(색·글꼴) 적용 후 화면 띄우기
        //    (Swing 화면은 이벤트 처리 스레드에서 만드는 것이 규칙)
        Theme.install();
        SwingUtilities.invokeLater(() ->
                new MainFrame(cinemaService, reservationService, salesService, audienceTypes).setVisible(true));
    }
}
