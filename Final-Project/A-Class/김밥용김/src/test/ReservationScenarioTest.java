package test;

import domain.CoupleSeat;
import domain.Movie;
import domain.PrimeSeat;
import domain.Screening;
import domain.Seat;
import domain.StandardSeat;
import exception.InvalidSeatException;
import exception.ReservationException;
import exception.SeatAlreadyReservedException;
import policy.CustomerType;
import policy.GroupDiscountPolicy;
import policy.MorningDiscountPolicy;
import reservation.Reservation;
import reservation.ReservationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 외부 라이브러리 없이 실행하는 시나리오 테스트.
 * 실행: java -cp out test.ReservationScenarioTest  (실패가 있으면 종료 코드 1)
 */
public class ReservationScenarioTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testListPrice();
        testDuplicateSeat();
        testInvalidSeat();
        testAtomicReservation();
        testMorningDiscount();
        testChildDiscount();
        testSeniorDiscount();
        testGroupDiscountAndCapacity();
        testBestPolicySelection();
        testCancel();
        testCustomerTypeByAge();
        testUnknownReservation();

        System.out.printf("%n결과: %d개 통과, %d개 실패%n", passed, failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    // ---------- 시나리오 ----------

    private static void testListPrice() {
        Reservation r = newService().reserve("홍길동", newScreening(19), List.of("A1", "A2"), CustomerType.ADULT);
        check("정상 예매: 정가 26,000원, 할인 없음", r.getTotalPrice() == 26000 && r.getDiscountAmount() == 0);
    }

    private static void testDuplicateSeat() {
        ReservationService service = newService();
        Screening s = newScreening(19);
        service.reserve("가", s, List.of("A1"), CustomerType.ADULT);
        check("이미 예매된 좌석은 예매 불가",
                throwsType(SeatAlreadyReservedException.class, () -> service.reserve("나", s, List.of("A1"), CustomerType.ADULT)));
    }

    private static void testInvalidSeat() {
        check("존재하지 않는 좌석(Z9)은 예외",
                throwsType(InvalidSeatException.class, () -> newService().reserve("가", newScreening(19), List.of("Z9"), CustomerType.ADULT)));
    }

    private static void testAtomicReservation() {
        ReservationService service = newService();
        Screening s = newScreening(19);
        check("같은 요청에 같은 좌석 두 번이면 예외",
                throwsType(InvalidSeatException.class, () -> service.reserve("가", s, List.of("A3", "A3"), CustomerType.ADULT)));
        check("예외가 나면 좌석이 예매되지 않음", !s.getSeat("A3").isReserved());

        service.reserve("나", s, List.of("A1"), CustomerType.ADULT);
        check("일부 좌석만 이미 예매된 요청은 전체 실패",
                throwsType(SeatAlreadyReservedException.class, () -> service.reserve("다", s, List.of("A3", "A1"), CustomerType.ADULT)));
        check("전체 실패 시 나머지 좌석(A3)도 예매되지 않음", !s.getSeat("A3").isReserved());
    }

    private static void testMorningDiscount() {
        Reservation r = newService().reserve("가", newScreening(10), List.of("A1", "A2"), CustomerType.ADULT);
        check("조조 할인: 26,000 -> 22,000", r.getTotalPrice() == 22000);
    }

    private static void testChildDiscount() {
        Reservation r = newService().reserve("가", newScreening(19), List.of("C1"), CustomerType.CHILD);
        check("어린이 할인: 15,000 -> 7,500", r.getTotalPrice() == 7500);
    }

    private static void testSeniorDiscount() {
        Reservation r = newService().reserve("가", newScreening(19), List.of("D1"), CustomerType.SENIOR);
        check("경로 할인: 커플석 18,000 -> 12,600", r.getTotalPrice() == 12600);
    }

    private static void testGroupDiscountAndCapacity() {
        ReservationService service = newService();
        Reservation four = service.reserve("가", newScreening(19), List.of("A1", "A2", "A3", "A4"), CustomerType.ADULT);
        check("단체 할인(4명): 52,000 -> 46,800", four.getTotalPrice() == 46800);

        Reservation three = service.reserve("나", newScreening(19), List.of("A1", "A2", "A3"), CustomerType.ADULT);
        check("3명은 단체 할인 없음", three.getDiscountAmount() == 0);

        Reservation couples = service.reserve("다", newScreening(19), List.of("D1", "D2"), CustomerType.ADULT);
        check("커플석 2개는 4명으로 환산되어 단체 할인: 36,000 -> 32,400", couples.getTotalPrice() == 32400);
    }

    private static void testBestPolicySelection() {
        Reservation r = newService().reserve("가", newScreening(10), List.of("A1", "A2"), CustomerType.CHILD);
        check("어린이 50%(13,000)가 조조 할인(22,000)보다 유리하므로 어린이 할인 선택", r.getTotalPrice() == 13000);
    }

    private static void testCancel() {
        ReservationService service = newService();
        Screening s = newScreening(19);
        Reservation r = service.reserve("가", s, List.of("A1", "A2"), CustomerType.ADULT);
        int before = s.getAvailableSeatCount();
        service.cancel(r.getReservationId());
        check("취소하면 좌석이 반환됨", s.getAvailableSeatCount() == before + 2);
        check("취소 상태로 변경됨", r.getStatus() == Reservation.Status.CANCELLED);
        check("이미 취소된 예매는 다시 취소 불가",
                throwsType(ReservationException.class, () -> service.cancel(r.getReservationId())));
        service.reserve("나", s, List.of("A1"), CustomerType.ADULT);
        check("취소된 좌석은 다시 예매 가능", s.getSeat("A1").isReserved());
    }

    private static void testCustomerTypeByAge() {
        check("12세는 어린이", CustomerType.fromAge(12) == CustomerType.CHILD);
        check("13세는 일반", CustomerType.fromAge(13) == CustomerType.ADULT);
        check("64세는 일반", CustomerType.fromAge(64) == CustomerType.ADULT);
        check("65세는 경로", CustomerType.fromAge(65) == CustomerType.SENIOR);
        check("0세는 예외", throwsType(IllegalArgumentException.class, () -> CustomerType.fromAge(0)));
    }

    private static void testUnknownReservation() {
        check("없는 예매번호 조회는 예외",
                throwsType(ReservationException.class, () -> newService().findById("RSV-NOPE")));
    }

    // ---------- 도우미 ----------

    private static ReservationService newService() {
        return new ReservationService(List.of(new MorningDiscountPolicy(), new GroupDiscountPolicy()));
    }

    private static Screening newScreening(int hour) {
        List<Seat> seats = new ArrayList<>();
        for (int n = 1; n <= 6; n++) seats.add(new StandardSeat("A" + n));
        for (int n = 1; n <= 6; n++) seats.add(new PrimeSeat("C" + n));
        for (int n = 1; n <= 3; n++) seats.add(new CoupleSeat("D" + n));
        Movie movie = new Movie("인터스텔라", 169, 13000);
        return new Screening(movie, 1, LocalDateTime.of(LocalDate.now(), LocalTime.of(hour, 0)), seats);
    }

    private static boolean throwsType(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
            return false;
        } catch (Throwable t) {
            return type.isInstance(t);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }
}
