package cinema.ui;

import cinema.policy.AudienceType;
import cinema.service.CinemaService;
import cinema.service.ReservationService;
import cinema.service.SalesService;
import cinema.ui.design.SegmentedControl;
import cinema.ui.design.Theme;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

/**
 * 프로그램의 메인 창.
 * 위쪽 헤더(제목 + 탭 전환 버튼)와 아래쪽 내용 영역으로 구성된다.
 */
public class MainFrame extends JFrame {

    public MainFrame(CinemaService cinemaService,
                     ReservationService reservationService,
                     SalesService salesService,
                     List<AudienceType> audienceTypes) {
        super("한성 시네마");

        ReservationPanel reservationPanel = new ReservationPanel(cinemaService, reservationService, audienceTypes);
        LookupPanel lookupPanel = new LookupPanel(reservationService);
        SalesPanel salesPanel = new SalesPanel(salesService);
        AdminPanel adminPanel = new AdminPanel(cinemaService);

        // 탭 순서와 같은 순서로 담아 둔다. 타입은 모두 Refreshable(인터페이스)
        List<Refreshable> pages = List.of(reservationPanel, lookupPanel, salesPanel, adminPanel);

        // ----- 내용 영역: CardLayout은 여러 화면 중 하나만 보여준다. -----
        CardLayout cardLayout = new CardLayout();
        JPanel content = new JPanel(cardLayout);
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        content.add(reservationPanel, "0");
        content.add(lookupPanel, "1");
        content.add(salesPanel, "2");
        content.add(adminPanel, "3");

        // ----- 헤더 -----
        SegmentedControl tabs = new SegmentedControl("예매", "조회·취소", "매출 통계", "관리자");
        tabs.setOnSelect(index -> {
            cardLayout.show(content, String.valueOf(index));
            pages.get(index).refresh();   // 어떤 화면이든 refresh()만 호출 (다형성)
        });

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        header.add(Theme.title("한성 시네마", 20), BorderLayout.WEST);
        JPanel tabHolder = Theme.clearPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        tabHolder.add(tabs);
        header.add(tabHolder, BorderLayout.CENTER);
        header.add(Theme.caption("좌석 예약 · 요금 관리"), BorderLayout.EAST);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
    }
}
