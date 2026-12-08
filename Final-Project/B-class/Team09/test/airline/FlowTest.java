package airline;

import airline.domain.booking.Booking;
import airline.domain.booking.SegmentType;
import airline.domain.flight.Airport;
import airline.domain.flight.Flight;
import airline.domain.seat.Seat;
import airline.domain.user.User;
import airline.payment.BankTransferPayment;
import airline.ui.BasePanel;
import airline.ui.BookingSession;
import airline.ui.PageRegistry;
import airline.ui.Screen;
import airline.ui.page.payment.MyBookingsPage;
import airline.ui.page.payment.PaymentPage;

import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static airline.TestSupport.check;
import static airline.TestSupport.equal;
import static airline.TestSupport.section;
import static airline.TestSupport.test;

/**
 * [통합] 화면 흐름 테스트.
 * 실제 페이지 객체의 버튼을 코드로 눌러 검색 → 항공권 선택 → 승객 → 좌석 → 결제 → 예약 완료 → 내 예약(체크인)까지 진행한다.
 * 화면 없이 실행하기 위해 MainFrame 대신 HeadlessAppContext를 쓴다.
 */
final class FlowTest {

    /** 정적 메서드만 쓰는 클래스이므로 객체 생성을 막는다. */
    private FlowTest() {
    }

    /** 이 파일의 테스트를 모두 실행한다 (AllTests가 호출). */
    static void run() {
        section("통합: 화면 흐름");

        test("김포↔제주 왕복: 검색부터 계좌이체 결제, 내 예약 체크인까지 화면 버튼으로 진행한다", () -> {
            TestWorld world = new TestWorld();
            User user = world.demoUser();
            BookingSession session = new BookingSession();
            HeadlessAppContext app = new HeadlessAppContext(world.services, user, session);

            onSwingThread(() -> {
                // 1) 항공권 검색: 김포 → 제주 왕복
                BasePanel search = PageRegistry.create(Screen.SEARCH, app);
                search.refresh();
                List<JComboBox<?>> airportBoxes = components(search)
                        .filter(c -> c instanceof JComboBox<?> box && box.getItemCount() > 0
                                && box.getItemAt(0) instanceof Airport)
                        .<JComboBox<?>>map(c -> (JComboBox<?>) c).toList();
                airportBoxes.get(0).setSelectedItem(Airport.GMP);    // 출발지
                airportBoxes.get(1).setSelectedItem(Airport.CJU);    // 도착지
                button(search, "왕복").doClick(0);
                button(search, "항공권 검색").doClick(0);
                check(Screen.FLIGHT_SELECT.check(session).isEmpty(), "검색 결과가 세션에 저장됨");

                // 2) 항공권 선택: 가는 편 첫 번째, 연결 가능한 오는 편 첫 번째
                BasePanel flights = PageRegistry.create(Screen.FLIGHT_SELECT, app);
                flights.refresh();
                flightList(flights, Airport.GMP).setSelectedIndex(0);
                flightList(flights, Airport.CJU).setSelectedIndex(0);
                button(flights, "다음: 승객 정보").doClick(0);
                check(Screen.PASSENGER.check(session).isEmpty(), "왕복 여정이 세션에 저장됨");

                // 3) 승객 정보: 시연용 예시 입력
                BasePanel passengers = PageRegistry.create(Screen.PASSENGER, app);
                passengers.refresh();
                button(passengers, "시연용 예시 입력").doClick(0);
                button(passengers, "다음: 좌석 선택").doClick(0);
                check(Screen.SEAT.check(session).isEmpty(), "검증된 승객이 세션에 저장됨");

                // 4) 좌석 선택: 배치도에서 한 좌석을 직접 누른 뒤 나머지는 자동 배정
                BasePanel seats = PageRegistry.create(Screen.SEAT, app);
                seats.refresh();
                JTabbedPane tabs = (JTabbedPane) components(seats)
                        .filter(JTabbedPane.class::isInstance).findFirst().orElseThrow();
                Flight outbound = session.getOutbound();
                Seat free = outbound.getSeats().stream()
                        .filter(s -> s.isAvailable() && s.getCabin() == session.getCriteria().cabin()
                                && s.getExtraFee() == 0)
                        .findFirst().orElseThrow();
                button((Container) tabs.getComponentAt(0), free.getCode()).doClick(0);
                equal(free, session.getSeat(SegmentType.OUTBOUND, session.getSeatedPassengers().get(0)),
                        "배치도에서 누른 좌석이 배정됨");
                button(seats, "모든 구간 자동 배정").doClick(0);
                check(session.allSeatsAssigned(), "왕복 모든 좌석 배정");

                // 승객 정보 페이지로 돌아갔다가 그대로 다음을 누르면 좌석이 유지되어야 한다
                passengers.refresh();
                button(passengers, "다음: 좌석 선택").doClick(0);
                check(session.allSeatsAssigned(), "승객 정보가 같으면 좌석 유지");
                button(seats, "다음: 결제").doClick(0);
                check(Screen.PAYMENT.check(session).isEmpty(), "결제 요청을 만들 수 있음");

                // 5) 결제: 가는 편 수하물 1단위 추가 후 계좌이체
                PaymentPage payment = new PaymentPage(app) {
                    /** 결제 확인창 대신 호출된다. 확인 문구에 계좌번호 원문이 없는지 검사하고 "예"로 응답한다. */
                    @Override
                    protected boolean confirm(String title, String message) {
                        check(!message.contains("12345678901"), "확인창에 계좌번호 원문이 없음");
                        return true;
                    }
                };
                payment.refresh();
                long before = world.services.booking().quoteTotal(session.toRequest()).total();
                JComboBox<?> baggage = components(payment)
                        .filter(c -> c instanceof JComboBox<?> box && box.getItemCount() > 1
                                && String.valueOf(box.getItemAt(0)).equals("추가 없음"))
                        .map(c -> (JComboBox<?>) c).findFirst().orElseThrow();
                baggage.setSelectedIndex(1);
                long after = world.services.booking().quoteTotal(session.toRequest()).total();
                check(after > before, "추가 수하물이 결제 금액에 반영됨");
                button(payment, "계좌이체").doClick(0);
                textField(payment, "계좌번호").setText("12345678901");
                textField(payment, "예금주").setText("홍길동");
                components(payment).filter(AbstractButton.class::isInstance).map(AbstractButton.class::cast)
                        .filter(b -> b.getText() != null && b.getText().endsWith("결제하기"))
                        .findFirst().orElseThrow().doClick(0);
                Booking booking = session.getLastBooking();
                check(booking != null && Screen.CONFIRMATION.check(session).isEmpty(), "예약 완료가 세션에 저장됨");
                check(booking.getPaymentMethod() instanceof BankTransferPayment, "계좌이체로 결제됨");
                equal(after, booking.getTotalPaid(), "요금표 금액으로 결제됨");
                equal("", textField(payment, "계좌번호").getText(), "결제 후 입력값 삭제");

                // 6) 예약 완료 → 내 예약
                BasePanel confirmation = PageRegistry.create(Screen.CONFIRMATION, app);
                confirmation.refresh();
                button(confirmation, "내 예약 보기").doClick(0);
                MyBookingsPage myBookings = new MyBookingsPage(app);
                myBookings.refresh();
                @SuppressWarnings("unchecked")
                JList<Booking> list = (JList<Booking>) components(myBookings)
                        .filter(JList.class::isInstance).findFirst().orElseThrow();
                list.setSelectedValue(booking, true);
                check(components(myBookings).filter(JLabel.class::isInstance).map(JLabel.class::cast)
                        .anyMatch(label -> booking.getBookingCode().equals(label.getText())), "상세에 예약번호 표시");

                // 7) 체크인: 버튼 활성 여부는 체크인 가능 시간과 같아야 하고, 시작 시각 이후에는 체크인할 수 있다
                equal(booking.getSegment(SegmentType.OUTBOUND).isCheckInOpen(world.clock.now()),
                        button(myBookings, "체크인").isEnabled(), "체크인 버튼 활성 여부");
                if (world.clock.now().isBefore(booking.getItinerary().getOutbound().getCheckInOpenTime())) {
                    world.clock.advance(Duration.between(world.clock.now(),
                            booking.getItinerary().getOutbound().getCheckInOpenTime()));
                    myBookings.refresh();
                }
                button(myBookings, "체크인").doClick(0);
                check(booking.getSegment(SegmentType.OUTBOUND).isCheckedIn(), "가는 편 체크인 완료");
                check(!booking.getSegment(SegmentType.INBOUND).isCheckedIn(), "오는 편은 그대로");

                check(app.navigations.containsAll(List.of(Screen.FLIGHT_SELECT, Screen.PASSENGER, Screen.SEAT,
                        Screen.PAYMENT, Screen.CONFIRMATION, Screen.MY_BOOKINGS)), "각 단계의 화면 이동 요청");
                button(confirmation, "새 예매").doClick(0);
                check(!session.hasSearch() && session.getLastBooking() == null, "새 예매 시 세션 초기화");
            });
        });
    }

    // ===== 화면 탐색 도우미 =====

    /** 컴포넌트와 그 안의 모든 하위 컴포넌트를 차례로 나열한다. */
    private static Stream<Component> components(Component component) {
        return Stream.concat(Stream.of(component), component instanceof Container container
                ? Arrays.stream(container.getComponents()).flatMap(FlowTest::components) : Stream.empty());
    }

    /** Swing 이벤트 스레드에서 실행하고 끝날 때까지 기다린다. 안에서 난 실패는 그대로 다시 던진다. */
    private static void onSwingThread(TestSupport.Body task) throws Exception {
        Exception[] failure = new Exception[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    task.run();
                } catch (Exception e) {
                    failure[0] = e;
                }
            });
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Error error) {
                throw error;
            }
            throw new AssertionError(cause);
        }
        if (failure[0] != null) {
            throw failure[0];
        }
    }

    /** 글자가 text인 버튼을 찾는다. */
    private static AbstractButton button(Container page, String text) {
        return components(page).filter(AbstractButton.class::isInstance).map(AbstractButton.class::cast)
                .filter(b -> text.equals(b.getText())).findFirst()
                .orElseThrow(() -> new AssertionError("버튼 없음: " + text));
    }

    /** 첫 항목의 출발지가 origin인 항공권 목록을 찾는다 (가는 편 목록 / 오는 편 목록 구분). */
    private static JList<?> flightList(Container page, Airport origin) {
        return components(page).filter(JList.class::isInstance).map(list -> (JList<?>) list)
                .filter(list -> list.getModel().getSize() > 0
                        && list.getModel().getElementAt(0) instanceof Flight flight && flight.getOrigin() == origin)
                .findFirst().orElseThrow(() -> new AssertionError("항공권 목록 없음: " + origin));
    }

    /** 제목 라벨이 label인 입력칸을 찾는다 (JLabel.setLabelFor로 연결된 칸). */
    private static JTextField textField(Container page, String label) {
        return components(page).filter(JLabel.class::isInstance).map(JLabel.class::cast)
                .filter(l -> label.equals(l.getText())).map(JLabel::getLabelFor)
                .filter(JTextField.class::isInstance).map(JTextField.class::cast).findFirst()
                .orElseThrow(() -> new AssertionError("입력칸 없음: " + label));
    }
}
