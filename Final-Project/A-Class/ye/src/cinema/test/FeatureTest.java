package cinema.test;

import cinema.exception.CinemaException;
import cinema.model.Movie;
import cinema.model.Reservation;
import cinema.model.ScreenType;
import cinema.model.Screening;
import cinema.model.layout.VipLayout;
import cinema.model.seat.Seat;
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
import cinema.repository.FileDataStore;
import cinema.repository.MemoryDataStore;
import cinema.repository.SampleData;
import cinema.service.CinemaService;
import cinema.service.ReservationService;
import cinema.service.SalesService;

import java.io.File;
import java.time.LocalTime;
import java.util.List;

/**
 * 주요 기능이 제대로 동작하는지 콘솔에서 확인하는 테스트.
 * 실제 저장 파일을 건드리지 않도록 MemoryDataStore를 사용한다.
 * 실행: 이 클래스의 main() 실행 → [통과]/[실패] 결과 출력
 */
public class FeatureTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        CinemaData data = SampleData.create();
        MemoryDataStore store = new MemoryDataStore();
        PriceCalculator calculator = new PriceCalculator(List.of(new MorningDiscount(), new LateNightDiscount(), new LunchDiscount()));
        CinemaService cinemaService = new CinemaService(data, store);
        ReservationService reservationService = new ReservationService(data, store, calculator);
        SalesService salesService = new SalesService(data);

        // 예시 데이터의 회차 (시간순): 08:30 2D, 11:00 3D, 14:00 IMAX, 17:30 2D, 22:30 2D(19세)
        List<Screening> s = cinemaService.getScreenings();
        Screening morning2D = s.get(0);
        Screening vip3D = s.get(1);
        Screening imax = s.get(2);
        Screening afternoon2D = s.get(3);
        Screening lateNight19 = s.get(4);

        System.out.println("===== 1. 요금 계산 =====");
        check("일반석 + 2D + 성인 = 12,000원",
                calculator.calculate(afternoon2D, seat(afternoon2D, "A1"), new Adult()) == 12000);
        check("프리미엄석 + IMAX + 성인 = 20,000원",
                calculator.calculate(imax, seat(imax, "E5"), new Adult()) == 20000);
        check("일반석 + 조조 + 청소년 = (12,000-4,000)×0.8 = 6,400원",
                calculator.calculate(morning2D, seat(morning2D, "A1"), new Youth()) == 6400);
        check("일반석 + 2D + 대학생 = 12,000×0.85 = 10,200원",
                calculator.calculate(afternoon2D, seat(afternoon2D, "A1"), new Student()) == 10200);
        Screening lunch = new Screening(99, morning2D.getMovie(), ScreenType.TWO_D, LocalTime.of(12, 30));
        check("일반석 + 점심(12:30) + 성인 = 12,000-1,000 = 11,000원",
                calculator.calculate(lunch, seat(lunch, "A1"), new Adult()) == 11000);
        check("커플석 + 심야 + 경로 = 14,000-2,000-5,000 = 7,000원",
                calculator.calculate(lateNight19, seat(lateNight19, "H1"), new Senior()) == 7000);

        check("VIP관 E5는 VIP석, 일반관 E5는 프리미엄석 (배치 규칙 분리)",
                seat(vip3D, "E5").getTypeName().equals("VIP석")
                        && seat(imax, "E5").getTypeName().equals("프리미엄석"));
        check("VIP석 + 3D + 성인 = 20,000+3,000 = 23,000원",
                calculator.calculate(vip3D, seat(vip3D, "E5"), new Adult()) == 23000);

        System.out.println("\n===== 2. 예매 =====");
        Reservation r1 = reservationService.reserve(imax,
                List.of(seat(imax, "E5"), seat(imax, "E6")),
                List.of(new Adult(), new Youth()));
        check("예매 성공, 예약번호 R0001 발급", r1.getId().equals("R0001"));
        check("예매한 좌석이 예약 상태로 바뀜", seat(imax, "E5").isReserved() && seat(imax, "E6").isReserved());
        check("합계 = 20,000 + 16,000 = 36,000원", r1.getTotalPrice() == 36000);
        check("잔여 좌석 80 → 78", imax.getSeatMap().countAvailable() == 78);

        System.out.println("\n===== 3. 예외 처리 =====");
        expectError("이미 예약된 좌석은 예매 불가",
                () -> reservationService.reserve(imax, List.of(seat(imax, "E5")), List.of(new Adult())));
        expectError("청소년은 19세 영화 예매 불가",
                () -> reservationService.reserve(lateNight19, List.of(seat(lateNight19, "A1")), List.of(new Youth())));
        expectError("좌석 수와 인원 수가 다르면 예매 불가",
                () -> reservationService.reserve(imax, List.of(seat(imax, "A1"), seat(imax, "A2")), List.of(new Adult())));
        expectError("좌석을 선택하지 않으면 예매 불가",
                () -> reservationService.reserve(imax, List.of(), List.<AudienceType>of()));
        expectError("없는 예약번호 조회 불가", () -> reservationService.findReservation("R9999"));
        Seat a3 = seat(afternoon2D, "A3");
        a3.reserve();
        expectError("같은 좌석 Seat.reserve() 두 번 호출 불가 (은닉성 - 상태 보호)", a3::reserve);
        a3.cancel();
        check("검사 실패 시 일부 좌석만 예약되는 일 없음 (A1, A2 그대로 빈자리)",
                !seat(imax, "A1").isReserved() && !seat(imax, "A2").isReserved());

        System.out.println("\n===== 4. 조회·취소 =====");
        check("예약번호 소문자로 조회 가능 (r0001)", reservationService.findReservation("r0001") == r1);
        reservationService.cancel("R0001");
        check("취소 후 좌석이 빈자리로 돌아옴", !seat(imax, "E5").isReserved() && !seat(imax, "E6").isReserved());
        expectError("취소된 예약은 조회 불가", () -> reservationService.findReservation("R0001"));

        System.out.println("\n===== 5. 매출 통계 =====");
        reservationService.reserve(afternoon2D, List.of(seat(afternoon2D, "B1")), List.of(new Adult()));
        reservationService.reserve(afternoon2D, List.of(seat(afternoon2D, "B2"), seat(afternoon2D, "B3")),
                List.of(new Youth(), new Senior()));
        // 12,000 + 9,600 + 7,000 = 28,600원
        check("총 매출 28,600원 (취소분 제외)", salesService.getTotalSales() == 28600);
        check("총 판매 3매", salesService.getTotalTickets() == 3);
        check("영화별 매출: 첫사랑의 계절 28,600원",
                salesService.getSalesByMovie().get("첫사랑의 계절") == 28600);
        check("관객 유형별: 성인 1, 청소년 1, 경로 1",
                salesService.getTicketsByAudience().get("성인") == 1
                        && salesService.getTicketsByAudience().get("청소년") == 1
                        && salesService.getTicketsByAudience().get("경로") == 1);

        System.out.println("\n===== 6. 관리자 기능 =====");
        Movie newMovie = cinemaService.addMovie("바다의 노래", 0, 95);
        check("영화 등록 성공", cinemaService.getMovies().contains(newMovie));
        expectError("같은 제목 영화 중복 등록 불가", () -> cinemaService.addMovie("바다의 노래", 12, 100));
        expectError("상영 시간 0분 영화 등록 불가", () -> cinemaService.addMovie("빈 영화", 0, 0));
        cinemaService.addScreening(newMovie, LocalTime.of(20, 0), ScreenType.THREE_D);
        check("회차 등록 후 시간순 정렬 (20:00 회차가 5번째)",
                cinemaService.getScreenings().get(4).getStartTime().equals(LocalTime.of(20, 0)));
        expectError("같은 시간 회차 중복 등록 불가",
                () -> cinemaService.addScreening(newMovie, LocalTime.of(14, 0), ScreenType.TWO_D));

        expectError("같은 상영관에서 시간이 겹치는 회차 등록 불가 (14:00~16:10 사이 15:00)",
                () -> cinemaService.addScreening(newMovie, LocalTime.of(15, 0), ScreenType.TWO_D));
        cinemaService.addScreening(newMovie, LocalTime.of(14, 0), ScreenType.TWO_D, new VipLayout());
        check("다른 상영관(VIP관)이면 같은 시간도 등록 가능", cinemaService.getScreenings().size() == 7);
        expectError("자정을 넘기는 회차와 겹치는 새벽 회차 등록 불가 (22:30~00:35 사이 00:00)",
                () -> cinemaService.addScreening(newMovie, LocalTime.of(0, 0), ScreenType.TWO_D));

        System.out.println("\n===== 7. 파일 저장·불러오기 =====");
        File temp = new File("test-data.dat");
        FileDataStore fileStore = new FileDataStore(temp.getName());
        fileStore.save(data);
        CinemaData loaded = fileStore.load();
        check("저장 후 불러오면 예약 2건 유지", loaded.getReservations().size() == 2);
        Screening loadedScreening = loaded.getReservations().get(0).getScreening();
        check("불러온 좌석 상태 유지 (B1 예약됨)", loadedScreening.getSeatMap().findSeat("B1").isReserved());
        check("다음 예약번호 이어서 발급 (R0004)", loaded.issueReservationId().equals("R0004"));
        temp.delete();

        System.out.println("\n==============================");
        System.out.printf("결과: 통과 %d개 / 실패 %d개%n", passed, failed);
    }

    // ----- 테스트 도우미 -----

    private static Seat seat(Screening screening, String code) {
        return screening.getSeatMap().findSeat(code);
    }

    private static void check(String name, boolean result) {
        if (result) {
            passed++;
            System.out.println("[통과] " + name);
        } else {
            failed++;
            System.out.println("[실패] " + name);
        }
    }

    /** 예외가 발생해야 통과 */
    private static void expectError(String name, Runnable action) {
        try {
            action.run();
            failed++;
            System.out.println("[실패] " + name + " (예외가 발생하지 않음)");
        } catch (CinemaException | IllegalArgumentException e) {
            passed++;
            System.out.println("[통과] " + name + " → \"" + e.getMessage() + "\"");
        }
    }
}
