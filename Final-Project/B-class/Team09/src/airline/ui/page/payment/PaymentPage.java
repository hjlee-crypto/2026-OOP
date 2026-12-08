package airline.ui.page.payment;

import airline.domain.booking.Booking;
import airline.exception.AirlineException;
import airline.payment.PaymentMethod;
import airline.service.BookingRequest;
import airline.service.BookingService;
import airline.ui.AppContext;
import airline.ui.BasePanel;
import airline.ui.Screen;
import airline.ui.UiTheme;
import airline.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * [C 담당] 5단계: 결제 페이지.
 *
 * ── 화면 구성 (위에서 아래로) ─────────────────────────────────
 *   (공용) 선택한 항공권 요약 바                     ← BasePanel이 자동으로 붙임
 *   ┌ 추가 수하물 ─ BaggagePanel ───────────────┐
 *   ┌ 요금 ─ PriceTablePanel (승객×구간 표, 총액) ┐
 *   ┌ 결제 수단 ─ [신용카드][계좌이체][간편결제]   ┐
 *   │   선택한 수단의 입력 폼 (CardLayout으로 교체) │
 *   [이전]                     [취소·환불 규정] [466,700원 결제하기]
 *
 * ── 페이지 계약 ────────────────────────────────────────────
 * 들어올 때: 여정, 승객, 모든 구간 좌석이 세션에 있음 → session().toRequest() 가능
 * 나갈 때:   createBooking 성공 → session().completeBooking(booking) → navigate(CONFIRMATION)
 *
 * ── 이 클래스가 하는 일 ──────────────────────────────────────
 * 부품(수하물표, 요금표, 결제 폼)을 배치하고 서로 연결하는 "조립" 역할만 한다.
 *   수하물이 바뀜 → recalculate() → 요금표와 결제 버튼 금액 갱신
 *   결제 버튼     → 선택된 폼.createPayment() → 확인 → BookingService.createBooking()
 * 금액 계산과 결제 정보 검사는 공용 코드(BookingService, CreditCardPayment 등)가 한다.
 */
public class PaymentPage extends BasePanel {

    /** 결제 수단 폼 목록. 여기에 한 줄 추가하면 선택 버튼과 화면이 자동으로 생긴다. */
    private final List<PaymentForm> forms = List.of(
            new CardPaymentForm(), new BankTransferForm(), new SimplePaymentForm());

    private final BaggagePanel baggagePanel = new BaggagePanel(this::recalculate);
    private final PriceTablePanel pricePanel = new PriceTablePanel();

    /** 결제 폼을 겹쳐 두고 하나만 보여주는 레이아웃 (탭처럼 동작) */
    private final CardLayout formCards = new CardLayout();
    private final JPanel formArea = new JPanel(formCards);
    private PaymentForm selectedForm = forms.get(0);
    /** 결제 수단 선택 버튼 (forms와 같은 순서) */
    private final List<JButton> tabs = new ArrayList<>();

    private final JButton payButton = UiTheme.primaryButton("결제하기");

    /** 수하물·요금·결제 수단 세 구역과 하단 버튼을 배치한다. */
    public PaymentPage(AppContext app) {
        super(app, Screen.PAYMENT);

        // 본문: 카드 세 개를 세로로 쌓는다
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.add(section("추가 수하물", baggagePanel));
        content.add(Box.createVerticalStrut(12));
        content.add(section("요금", pricePanel));
        content.add(Box.createVerticalStrut(12));
        content.add(section("결제 수단", createPaymentArea()));
        setScrollableContent(content);

        // 하단 버튼
        addBackButton();
        JButton policyButton = UiTheme.secondaryButton("취소·환불 규정");
        policyButton.addActionListener(e -> showRefundPolicy());
        addFooterButton(policyButton);
        payButton.addActionListener(e -> pay());
        addFooterButton(payButton);
    }

    // ===== 화면이 보일 때 =====

    /** 좌석 페이지에서 넘어오거나 다시 돌아올 때마다 세션 값으로 다시 그린다. */
    @Override
    protected void onShow() {
        baggagePanel.rebuild(session());   // 승객이 바뀌었을 수 있으므로 수하물표를 새로 만든다
        recalculate();
    }

    /** 요금표와 결제 버튼의 금액을 세션의 최신 내용으로 다시 계산한다. */
    private void recalculate() {
        BookingRequest request = session().toRequest();          // 수하물이 바뀌면 요청도 새로 만들어야 한다
        long total = pricePanel.update(app.getBookingService(), request);
        payButton.setText(Formats.money(total) + " 결제하기");
    }

    // ===== 결제 =====

    /** 결제 버튼 동작. 결제 객체 생성 → 금액 확인창 → 예약 확정 → 입력 지우기 → 예약 완료 페이지 이동 순서로 처리한다. */
    private void pay() {
        BookingService service = app.getBookingService();
        try {
            // 1) 선택된 폼에서 결제 수단 객체 만들기 (형식이 틀리면 InvalidPaymentInfoException)
            PaymentMethod method = selectedForm.createPayment();
            BookingRequest request = session().toRequest();
            long total = service.quoteTotal(request).total();

            // 2) 최종 확인: 금액, 결제 수단, 가려진 번호만 보여준다
            String summary = Formats.money(total) + "\n" + method.getDisplayName() + "\n" + method.getMaskedInfo();
            if (!confirm("결제", summary)) {
                return;
            }

            // 3) 예약 확정: 좌석 확보 → 결제 → 저장 (실패하면 서비스가 좌석을 되돌린다)
            Booking booking = service.createBooking(app.getCurrentUser(), request, method);

            // 4) 입력했던 카드번호 등을 지우고 결과를 세션에 남긴 뒤 완료 페이지로
            forms.forEach(PaymentForm::clear);
            session().completeBooking(booking);
            app.navigate(Screen.CONFIRMATION);
        } catch (AirlineException e) {
            showError(e);   // 예외 종류별 제목: "결제 정보 확인", "결제 실패" 등
        }
    }

    /** 이 여정의 취소·환불 규정 표를 창으로 띄운다 (왕복도 같은 노선이라 가는 편 규정을 사용). */
    private void showRefundPolicy() {
        new RefundPolicyDialog(SwingUtilities.getWindowAncestor(this),
                session().requireItinerary().getOutbound().getCancellationPolicy()).setVisible(true);
    }

    // ===== 결제 수단 영역 만들기 =====

    /** [신용카드][계좌이체][간편결제] 선택 버튼 + 그 아래 폼 영역 */
    private JComponent createPaymentArea() {
        JPanel tabRow = new JPanel(new GridLayout(1, forms.size(), 0, 0));
        tabRow.setOpaque(false);
        tabRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        formArea.setOpaque(false);
        formArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (PaymentForm form : forms) {
            formArea.add(form.getComponent(), form.getTitle());   // CardLayout: 이름표(title)로 꺼내 보인다

            JButton tab = new JButton(form.getTitle());
            tab.addActionListener(e -> selectForm(form));
            tabs.add(tab);
            tabRow.add(tab);
        }
        selectForm(selectedForm);   // 처음에는 신용카드

        JPanel area = new JPanel();
        area.setLayout(new BoxLayout(area, BoxLayout.Y_AXIS));
        area.setOpaque(false);
        tabRow.setMaximumSize(tabRow.getPreferredSize());   // 버튼 줄이 가로로 늘어나지 않게
        area.add(tabRow);
        area.add(Box.createVerticalStrut(18));
        area.add(formArea);
        return area;
    }

    /** 결제 수단을 바꾼다: 아래 폼을 교체하고, 선택된 버튼만 진한 색으로 칠한다. */
    private void selectForm(PaymentForm form) {
        selectedForm = form;
        formCards.show(formArea, form.getTitle());
        for (int i = 0; i < forms.size(); i++) {
            styleTab(tabs.get(i), forms.get(i) == form);
        }
    }

    /** 결제 수단 버튼 모양: 선택되면 진한 파랑, 아니면 흰 바탕 */
    private static void styleTab(JButton tab, boolean selected) {
        tab.setFont(UiTheme.font(Font.BOLD, 14));
        tab.setFocusPainted(false);
        tab.setOpaque(true);
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tab.setBackground(selected ? UiTheme.PRIMARY : Color.WHITE);
        tab.setForeground(selected ? Color.WHITE : UiTheme.TEXT);
        tab.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected ? UiTheme.PRIMARY : UiTheme.BORDER),
                BorderFactory.createEmptyBorder(9, 28, 9, 28)));
    }

    // ===== 배치 도우미 =====

    /** 제목이 있는 흰색 카드 하나 */
    private static JPanel section(String title, JComponent body) {
        JPanel card = UiTheme.card(new BorderLayout(0, 12));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(UiTheme.heading(title), BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }
}
