package cinema;

import cinema.auth.FileUserRepository;
import cinema.auth.InMemoryUserRepository;
import cinema.auth.User;
import cinema.auth.UserService;
import cinema.exception.*;
import cinema.model.*;
import cinema.pricing.*;
import cinema.service.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Supplier;

/** JUnit 없이 돌리는 간단한 자체 테스트. 실행: java -cp out:testout cinema.SelfTest */
public final class SelfTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        LocalDate day = LocalDate.of(2026, 12, 5);
        LocalDateTime[] now = {day.atTime(8, 0)};
        Supplier<LocalDateTime> clock = () -> now[0];
        CinemaCatalog catalog = CinemaCatalog.withSampleData(day, 2);
        PriceCalculator calc = new PriceCalculator(List.of(
                new MorningDiscount(), new NightDiscount(), new ChildDiscount(), new TeenDiscount(), new SeniorDiscount()));
        ReservationService svc = new ReservationService(calc, new TimeBasedRefundPolicy(), clock);

        Showtime normal = catalog.getShowtimes().stream()
                .filter(s -> s.getScreen() instanceof NormalScreen && s.getMovie().getRating() == AgeRating.ALL && s.getStartTime().getHour() >= 14)
                .findFirst().orElseThrow();
        Showtime imax = catalog.getShowtimes().stream()
                .filter(s -> s.getScreen() instanceof ImaxScreen && s.getStartTime().getHour() >= 14)
                .findFirst().orElseThrow();

        // --- 좌석 ---
        check("일반석 추가요금 0", normal.getSeat("A1").getSurcharge() == 0);
        check("프리미엄 E5 +2000", normal.getSeat("E5") instanceof PremiumSeat && normal.getSeat("E5").getSurcharge() == 2000);
        check("IMAX VIP I5 +5000", imax.getSeat("I5") instanceof VipSeat && imax.getSeat("I5").getSurcharge() == 5000);
        check("표시 코드 E05", normal.getSeat("E5").getDisplayCode().equals("E05"));
        check("통로 설정", normal.getScreen().getAisleAfterCols().length == 2);
        check("잘못된 좌석 예외", throwsOf(() -> normal.getSeat("Z99"), InvalidSeatException.class));

        // --- 요금 ---
        check("성인 일반 12000", svc.quote(normal, "A1", CustomerType.ADULT).finalPrice() == 12000);
        check("성인 프리미엄 14000", svc.quote(normal, "E5", CustomerType.ADULT).finalPrice() == 14000);
        check("어린이 50%", svc.quote(normal, "A1", CustomerType.CHILD).finalPrice() == 6000);
        check("경로 40%", svc.quote(normal, "A1", CustomerType.SENIOR).finalPrice() == 7200);

        // --- 심야 할인(확장 사례) ---
        Showtime late = catalog.getShowtimes().stream()
                .filter(x -> x.getScreen() instanceof NormalScreen && x.getStartTime().getHour() >= 21)
                .findFirst().orElseThrow();
        check("심야 상영 성인 11000 (-1000)", svc.quote(late, "A1", CustomerType.ADULT).finalPrice() == 11000);
        check("심야 아닌 상영은 할인 없음", svc.quote(normal, "A1", CustomerType.ADULT).finalPrice() == 12000);

        // --- 예매/취소 ---
        Reservation r = svc.reserve(normal, "tester1", List.of(
                SeatRequest.of("A1", CustomerType.ADULT), SeatRequest.of("A2", CustomerType.CHILD)));
        check("예매 후 좌석 점유", normal.getSeat("A1").isReserved());
        check("합계 18000", r.getTotalPrice() == 18000);
        check("중복 예매 거부", throwsOf(() -> svc.reserve(normal, "x", List.of(
                SeatRequest.of("A3", CustomerType.ADULT), SeatRequest.of("A1", CustomerType.ADULT))),
                SeatAlreadyReservedException.class));
        check("원자성: 실패 시 A3 미점유", !normal.getSeat("A3").isReserved());
        check("고객별 조회", svc.findByCustomer("tester1").size() == 1);
        int refund = svc.cancel(r.getId());
        check("취소 환불 18000(100%)", refund == 18000);
        check("취소 후 좌석 해제", !normal.getSeat("A1").isReserved());
        check("이중 취소 거부", throwsOf(() -> svc.cancel(r.getId()), CinemaException.class));
        List<SeatRequest> nine = new java.util.ArrayList<>();
        for (int c = 1; c <= 9; c++) {
            nine.add(SeatRequest.of("B" + c, CustomerType.ADULT));
        }
        check("9석 초과 거부", throwsOf(() -> svc.reserve(normal, "x", nine), CinemaException.class));

        // 연령 제한
        Showtime adult = catalog.getShowtimes().stream()
                .filter(s -> s.getMovie().getRating() == AgeRating.AGE_19 && s.getStartTime().getHour() >= 14)
                .findFirst().orElseThrow();
        check("19금 어린이 거부", throwsOf(() -> svc.reserve(adult, "x",
                List.of(SeatRequest.of("A1", CustomerType.CHILD))), CinemaException.class));

        // 시간대 환불
        Reservation r2 = svc.reserve(normal, "tester1", List.of(SeatRequest.of("C1", CustomerType.ADULT)));
        now[0] = normal.getStartTime().minusMinutes(45);
        check("45분 전 50% 환불", svc.previewRefund(r2.getId()) == 6000);
        now[0] = normal.getStartTime().minusMinutes(10);
        check("10분 전 취소 불가", throwsOf(() -> svc.cancel(r2.getId()), CancellationNotAllowedException.class));
        now[0] = normal.getStartTime().plusMinutes(1);
        check("시작 후 예매 거부", throwsOf(() -> svc.reserve(normal, "x",
                List.of(SeatRequest.of("D1", CustomerType.ADULT))), CinemaException.class));
        now[0] = day.atTime(8, 0);

        // --- 인증 ---
        UserService users = new UserService(new InMemoryUserRepository());
        User u = users.register("movie_fan", "pass123", "pass123", "홍길동");
        check("가입 성공", u.getId().equals("movie_fan") && u.getName().equals("홍길동"));
        check("해시 저장(평문 아님)", !u.toString().contains("pass123"));
        check("로그인 성공", users.login("movie_fan", "pass123").getId().equals("movie_fan"));
        check("틀린 비밀번호", throwsOf(() -> users.login("movie_fan", "wrong999"), LoginFailedException.class));
        check("없는 아이디", throwsOf(() -> users.login("nobody1", "pass123"), LoginFailedException.class));
        check("중복 아이디", throwsOf(() -> users.register("movie_fan", "pass123", "pass123", "다른"), DuplicateUserException.class));
        check("확인 불일치", throwsOf(() -> users.register("user_a1", "pass123", "pass124", "가"), InvalidUserInputException.class));
        check("짧은 비밀번호", throwsOf(() -> users.register("user_a2", "a1", "a1", "가"), InvalidUserInputException.class));
        check("숫자 없는 비밀번호", throwsOf(() -> users.register("user_a3", "abcdefgh", "abcdefgh", "가"), InvalidUserInputException.class));
        check("대문자 아이디는 소문자로 정규화", users.register("BigUser1", "pass123", "pass123", "가").getId().equals("biguser1")
                && users.login("BIGUSER1", "pass123") != null);
        check("짧은 아이디 거부", throwsOf(() -> users.register("ab", "pass123", "pass123", "가"), InvalidUserInputException.class));

        Path tmp = Files.createTempFile("users", ".txt");
        Files.delete(tmp);
        new UserService(new FileUserRepository(tmp)).register("saved_user", "pass123", "pass123", "저장");
        UserService reopened = new UserService(new FileUserRepository(tmp));
        check("파일 저장 후 재시작 로그인", reopened.login("saved_user", "pass123").getName().equals("저장"));
        check("파일에 평문 없음", !Files.readString(tmp).contains("pass123"));
        Files.deleteIfExists(tmp);

        System.out.println("\n통과 " + passed + " / 실패 " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  OK   " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name);
        }
    }

    private static boolean throwsOf(Runnable r, Class<? extends Throwable> type) {
        try {
            r.run();
            return false;
        } catch (Throwable t) {
            return type.isInstance(t);
        }
    }
}
