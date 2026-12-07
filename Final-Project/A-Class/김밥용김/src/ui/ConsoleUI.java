package ui;

import domain.Screening;
import exception.ReservationException;
import policy.CustomerType;
import reservation.Reservation;
import reservation.ReservationService;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.stream.Collectors;

/** 콘솔 입출력만 담당한다. 요금 계산과 좌석 상태 관리는 도메인·서비스에 맡긴다. */
public class ConsoleUI {
    private final ReservationService service;
    private final Scanner scanner = new Scanner(System.in);
    private final SeatMapFormatter seatMapFormatter = new SeatMapFormatter();
    private final ReceiptFormatter receiptFormatter = new ReceiptFormatter();

    public ConsoleUI(ReservationService service) {
        this.service = service;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            try {
                int choice = readInt("메뉴 선택 > ");
                switch (choice) {
                    case 1 -> showScreenings();
                    case 2 -> showSeatMap();
                    case 3 -> reserve();
                    case 4 -> showMyReservations();
                    case 5 -> cancelReservation();
                    case 0 -> {
                        System.out.println("이용해 주셔서 감사합니다.");
                        running = false;
                    }
                    default -> System.out.println("[오류] 0~5 사이의 메뉴를 선택해 주세요.");
                }
            } catch (ReservationException | IllegalArgumentException e) {
                System.out.println("[오류] " + e.getMessage());
            } catch (NoSuchElementException e) { // 입력 스트림이 끝난 경우
                System.out.println("\n입력이 종료되어 프로그램을 마칩니다.");
                running = false;
            } catch (RuntimeException e) {
                System.out.println("[알 수 없는 오류] " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n===== 영화 예매 시스템 =====");
        System.out.println("1. 상영 목록  2. 좌석 조회  3. 예매하기  4. 내 예매 조회  5. 예매 취소  0. 종료");
    }

    private void showScreenings() {
        System.out.println("--- 상영 목록 ---");
        List<Screening> list = service.getScreenings();
        for (int i = 0; i < list.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, list.get(i));
        }
    }

    private void showSeatMap() {
        Screening screening = service.getScreening(readInt("상영 번호 > "));
        System.out.println(seatMapFormatter.format(screening));
    }

    private void reserve() {
        showScreenings();
        Screening screening = service.getScreening(readInt("예매할 상영 번호 > "));
        System.out.println(seatMapFormatter.format(screening));

        String name = readLine("예매자 이름 > ");
        CustomerType type = CustomerType.fromAge(readInt("나이 > "));
        System.out.println("고객 유형: " + type.getLabel());
        List<String> seatCodes = Arrays.stream(readLine("좌석 번호(쉼표로 구분, 예: A1,A2) > ").split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        Reservation reservation = service.reserve(name, screening, seatCodes, type);
        System.out.println("예매가 완료되었습니다!");
        System.out.println(receiptFormatter.format(reservation));
    }

    private void showMyReservations() {
        List<Reservation> list = service.findByCustomer(readLine("예매자 이름 > "));
        if (list.isEmpty()) {
            System.out.println("예매 내역이 없습니다.");
            return;
        }
        list.forEach(r -> System.out.println(receiptFormatter.format(r)));
    }

    private void cancelReservation() {
        service.cancel(readLine("취소할 예매번호(예: RSV-1A2B3C4D) > "));
        System.out.println("예매가 취소되었습니다.");
    }

    /** 숫자가 아닌 입력이 들어오면 다시 입력받는다. */
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[오류] 숫자를 입력해 주세요.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}
