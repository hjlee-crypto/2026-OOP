package airline.ui.page.search;

import airline.domain.flight.Route;
import airline.domain.passenger.AgeCalculator;
import airline.exception.AirlineException;
import airline.ui.UiTheme;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;

/**
 * [A 담당] 만 나이 계산기 창.
 * 생년월일 8자리를 입력받아 탑승일(가는 날) 기준 만 나이와 승객 유형(성인·소아·유아)을 보여 준다.
 *
 * 계산 규칙은 직접 만들지 않고 도메인 클래스에 맡긴다.
 *   - 만 나이 계산:      AgeCalculator.calculate()
 *   - 국내선/국제선 판단: Route.isDomestic()   (노선 클래스 한 곳에서만 판단)
 */
public final class AgeCalculatorDialog {

    /** 정적 메서드만 쓰는 클래스이므로 객체 생성을 막는다. */
    private AgeCalculatorDialog() { }

    /**
     * 입력 창을 띄우고 결과를 알림창으로 보여 준다.
     * @param parent    창을 띄울 기준 컴포넌트
     * @param departure 탑승일 (검색 페이지의 가는 날). null이면 계산하지 않는다.
     * @param route     현재 선택한 노선. null이면 승객 유형 판정 없이 만 나이만 보여 준다.
     */
    public static void show(Component parent, LocalDate departure, Route route) {
        if (departure == null) {
            JOptionPane.showMessageDialog(parent, "가는 날을 먼저 선택하세요.",
                    "만 나이 계산기", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField birthInput = new JTextField(12);
        JPanel input = new JPanel(new GridLayout(0, 1, 6, 6));
        input.add(new JLabel("탑승일: " + departure));
        input.add(UiTheme.muted("생년월일 8자리 (예: 20141113)"));
        input.add(birthInput);

        int choice = JOptionPane.showConfirmDialog(parent, input, "만 나이 계산기",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            AgeCalculator.AgeResult result = AgeCalculator.calculate(birthInput.getText(), departure);
            JOptionPane.showMessageDialog(parent, describe(result, route), "만 나이 계산 결과",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AirlineException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "생년월일 입력 오류",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * 결과 문구를 만든다. 노선이 있으면 그 노선 기준 승객 유형을 덧붙인다.
     * 국내선과 국제선은 성인 기준 나이가 달라서(국내선 13세, 국제선 12세) 노선이 필요하다.
     */
    static String describe(AgeCalculator.AgeResult result, Route route) {
        if (route == null) {
            return result.describe();
        }
        boolean domestic = route.isDomestic();
        return result.describe() + "\n" + (domestic ? "국내선" : "국제선") + " 기준: "
                + result.typeFor(domestic).getDisplayName();
    }
}
