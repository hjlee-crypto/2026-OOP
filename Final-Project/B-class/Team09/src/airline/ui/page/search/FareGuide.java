package airline.ui.page.search;

import airline.ui.UiTheme;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * [A 담당] 요금 안내 버튼.
 * 검색 페이지와 항공권 선택 페이지가 같은 버튼을 쓰도록 버튼 생성 코드를 한 곳에 둔다.
 */
final class FareGuide {

    /** 버튼 글자와 창 제목 */
    private static final String TITLE = "요금 안내";

    /** 창에 표시할 운임 기준 */
    private static final String MESSAGE = """
            승객별 운임
            • 성인: 기본 운임 100% + 세금·유류할증료
            • 소아: 기본 운임 75% + 세금·유류할증료
            • 유아: 국내선 무료, 국제선 기본 운임 10% (세금·유류할증료 면제), 좌석 없음

            임박 예약 할인 (운임에만 적용, 가장 큰 할인율 하나만 적용)
            • 출발 7일 이내 운임 5% 할인
            • 출발 72시간 이내 운임 10% 할인
            • 출발 24시간 이내 운임 20% 할인

            표시 금액
            • 달력·항공권 목록: 세금 포함 성인 1인 요금
            • 예상 합계: 선택한 구간 × 전체 인원 (좌석·수하물 요금 제외)
            """;

    /** 정적 메서드만 쓰는 클래스이므로 객체 생성을 막는다. */
    private FareGuide() { }

    /**
     * 누르면 요금 안내 창을 띄우는 버튼을 만든다.
     * @param parent 창을 띄울 기준 컴포넌트
     */
    static JButton button(Component parent) {
        JButton button = UiTheme.secondaryButton(TITLE);
        button.addActionListener(e ->
                JOptionPane.showMessageDialog(parent, MESSAGE.strip(), TITLE, JOptionPane.INFORMATION_MESSAGE));
        return button;
    }
}
