package cinema.ui;

import cinema.exception.CinemaException;
import cinema.model.Movie;
import cinema.model.Reservation;
import cinema.model.Showtime;
import cinema.model.Ticket;
import cinema.pricing.*;
import cinema.service.CinemaCatalog;
import cinema.service.ReservationService;
import cinema.service.SeatRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** 콘솔 UI. 입출력만 담당하고 업무 로직은 서비스에 위임한다. (GUI 는 cinema.ui.gui.GuiApp) */
public class ConsoleApp {
    private final Scanner in = new Scanner(System.in);
    private final CinemaCatalog catalog;
    private final ReservationService service;

    public ConsoleApp(CinemaCatalog catalog, ReservationService service) {
        this.catalog = catalog;
        this.service = service;
    }

    public static void main(String[] args) {
        CinemaCatalog catalog = CinemaCatalog.withSampleData(LocalDate.now().plusDays(1));
        PriceCalculator calculator = new PriceCalculator(List.of(
                new MorningDiscount(), new NightDiscount(), new ChildDiscount(), new TeenDiscount(), new SeniorDiscount()));
        ReservationService service = new ReservationService(calculator, new TimeBasedRefundPolicy(), LocalDateTime::now);
        new ConsoleApp(catalog, service).run();
    }

    public void run() {
        System.out.println("=== 영화관 좌석 예약 및 요금 관리 시스템 ===");
        while (true) {
            System.out.println("\n1.영화 목록  2.상영 시간표  3.좌석 배치도  4.예약하기  5.내 예약 조회  6.예약 취소  0.종료");
            String menu = prompt("메뉴 선택> ");
            if (menu == null || menu.equals("0")) {
                System.out.println("이용해 주셔서 감사합니다.");
                return;
            }
            try {
                switch (menu) {
                    case "1" -> showMovies();
                    case "2" -> showShowtimes();
                    case "3" -> showSeatMap();
                    case "4" -> reserve();
                    case "5" -> showMyReservations();
                    case "6" -> cancel();
                    default -> System.out.println("올바른 메뉴 번호를 입력하세요.");
                }
            } catch (CinemaException e) {
                System.out.println("[오류] " + e.getMessage());
            } catch (InputEndedException e) {
                return;
            }
        }
    }

    private void showMovies() {
        System.out.println("-- 상영 영화 --");
        for (Movie m : catalog.getMovies()) {
            System.out.println(" - " + m);
        }
    }

    private void showShowtimes() {
        System.out.println("-- 상영 시간표 --");
        catalog.getShowtimes().forEach(s -> System.out.println(s.summary()));
    }

    private void showSeatMap() {
        Showtime s = chooseShowtime();
        if (s != null) System.out.println(s.renderSeatMap());
    }

    private void reserve() {
        showShowtimes();
        Showtime showtime = chooseShowtime();
        if (showtime == null) return;
        System.out.println(showtime.renderSeatMap());

        String name = required("예약자 이름> ");
        int count = readInt("예약할 좌석 수> ");
        List<SeatRequest> requests = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            String code = required(i + "번째 좌석 번호(예: A1)> ");
            int age = readInt(i + "번째 관람자 나이> ");
            requests.add(new SeatRequest(code, age));
        }

        Reservation r = service.reserve(showtime, name, requests);
        printReceipt(r);
    }

    private void showMyReservations() {
        String name = required("예약자 이름> ");
        List<Reservation> list = service.findByCustomer(name);
        if (list.isEmpty()) {
            System.out.println("예약 내역이 없습니다.");
            return;
        }
        list.forEach(this::printReceipt);
    }

    private void cancel() {
        String id = required("취소할 예약 번호(예: R0001)> ");
        Reservation r = service.find(id);
        printReceipt(r);
        int refund = service.cancel(id);
        System.out.printf("취소되었습니다. 환불 금액: %,d원%n", refund);
    }

    private void printReceipt(Reservation r) {
        System.out.println("----------------------------------");
        System.out.printf("예약번호 %s | %s | %s%n", r.getId(), r.getCustomerName(), r.getStatus().getLabel());
        System.out.println(r.getShowtime().summary());
        for (Ticket t : r.getTickets()) {
            String discounts = t.getAppliedDiscounts().isEmpty() ? "할인 없음" : String.join(", ", t.getAppliedDiscounts());
            System.out.printf("  %s (%s, %s) %,d원 → %,d원 [%s]%n",
                    t.getSeat().getCode(), t.getSeat().getTypeName(), t.getCustomerType().getLabel(),
                    t.getBasePrice(), t.getFinalPrice(), discounts);
        }
        System.out.printf("총 결제 금액: %,d원%n", r.getTotalPrice());
        System.out.println("----------------------------------");
    }

    private Showtime chooseShowtime() {
        int id = readInt("상영 번호> ");
        return catalog.findShowtime(id).orElseGet(() -> {
            System.out.println("존재하지 않는 상영 번호입니다.");
            return null;
        });
    }

    private String prompt(String msg) {
        System.out.print(msg);
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    private String required(String msg) {
        String s = prompt(msg);
        if (s == null) throw new InputEndedException();
        return s;
    }

    private int readInt(String msg) {
        while (true) {
            String s = required(msg);
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("숫자를 입력하세요.");
            }
        }
    }

    private static class InputEndedException extends RuntimeException {
    }
}
