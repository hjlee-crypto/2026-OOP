package airline.ui.page.payment;

import airline.policy.CancellationPolicy;
import airline.policy.FeeTier;
import airline.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * 취소·환불 규정 창: 출발까지 남은 시간에 따라 수수료가 어떻게 달라지는지 보여주는 표.
 *
 *   취소 시점                      취소 수수료
 *   출발 7일 전까지                  없음
 *   출발 7일 이내 ~ 24시간 전        운임의 10%
 *   출발 24시간 이내                 운임의 20%
 *
 * 표의 숫자는 CancellationPolicy.getFeeTable()에서 가져온다.
 * 규정(국내선/국제선 클래스)의 값을 바꾸면 이 표도 자동으로 바뀐다 → 화면에 숫자를 따로 적지 않는다.
 * 결제 페이지의 [취소·환불 규정] 버튼이 열고, 내 예약의 취소 창(CancelQuoteDialog)도 rows()와 tierIndex()를 쓴다.
 */
public class RefundPolicyDialog extends JDialog {

    /** 규정 이름을 제목으로 하는 모달 창을 만들고, 출발까지 남은 시간 구간별 수수료율 표를 채운다. */
    public RefundPolicyDialog(Window owner, CancellationPolicy policy) {
        super(owner, policy.getName(), ModalityType.APPLICATION_MODAL);   // 닫기 전까지 뒤 화면 조작 불가

        ReadOnlyTable table = new ReadOnlyTable(new String[]{"취소 시점", "취소 수수료"}, 1);
        table.setRows(rows(policy));
        table.setColumnWidth(0, 260);
        table.setColumnWidth(1, 140);

        JButton close = UiTheme.secondaryButton("닫기");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(close);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        root.add(table.getView(), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(close);   // Enter 키로 닫기
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /**
     * 기준표를 [취소 시점, 취소 수수료] 문자열 줄로 바꾼다 (화면과 분리 → 테스트 가능).
     * 기준표는 남은 시간이 긴 줄부터 오므로, 바로 앞 줄의 기준 시간이 이 줄의 "이내" 경계가 된다.
     */
    public static List<String[]> rows(CancellationPolicy policy) {
        List<FeeTier> table = policy.getFeeTable();
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < table.size(); i++) {
            FeeTier tier = table.get(i);
            String period;
            if (i == 0) {
                period = "출발 " + span(tier.minTimeBefore()) + " 전까지";                    // 가장 이른 구간
            } else if (tier.minTimeBefore().isZero()) {
                period = "출발 " + span(table.get(i - 1).minTimeBefore()) + " 이내";           // 마지막 구간
            } else {
                period = "출발 " + span(table.get(i - 1).minTimeBefore()) + " 이내 ~ "
                        + span(tier.minTimeBefore()) + " 전";                                // 중간 구간
            }
            String fee = tier.feeRatePercent() == 0 ? "없음" : "운임의 " + tier.feeRatePercent() + "%";
            rows.add(new String[]{period, fee});
        }
        return rows;
    }

    /**
     * 출발까지 이만큼 남았을 때 기준표의 몇 번째 줄이 적용되는지 (0부터).
     * 위에서부터 "남은 시간 ≥ 기준 시간"인 첫 줄이다. 공용 getFeeRate()와 같은 규칙.
     */
    public static int tierIndex(CancellationPolicy policy, Duration timeBeforeDeparture) {
        List<FeeTier> table = policy.getFeeTable();
        for (int i = 0; i < table.size(); i++) {
            if (timeBeforeDeparture.compareTo(table.get(i).minTimeBefore()) >= 0) {
                return i;
            }
        }
        return table.size() - 1;
    }

    /** 기간 표시: 2일 이상이고 하루 단위로 나누어떨어지면 "7일", 아니면 "24시간" */
    static String span(Duration duration) {
        if (duration.toDays() >= 2 && duration.toHours() % 24 == 0) {
            return duration.toDays() + "일";
        }
        return duration.toHours() + "시간";
    }
}
