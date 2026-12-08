package airline.ui.page.payment;

import airline.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 결제·예약 화면에서 여러 번 쓰는 "보기 전용 표".
 * 요금표, 승객 표, 취소 수수료 표, 규정 표가 모두 이 클래스를 쓴다 (같은 코드를 여러 번 쓰지 않기 위해).
 *
 *  - 셀을 클릭해도 수정되지 않는다
 *  - 지정한 열은 오른쪽 정렬 (금액, 수수료율 등 숫자)
 *  - 지정한 줄은 강조 (연한 파랑 바탕 + 굵은 글씨) → 취소 창에서 "지금 적용되는 구간" 표시에 사용
 *  - 스크롤 없이 표 전체를 보여준다 (줄 수가 적은 표 전용)
 *
 * 사용법:
 *   ReadOnlyTable table = new ReadOnlyTable(new String[]{"구간", "금액"}, 1);   // 1번 열 오른쪽 정렬
 *   table.setRows(rows);
 *   panel.add(table.getView());
 */
public class ReadOnlyTable {

    private final DefaultTableModel model;
    private final JTable table;
    private final JPanel view = new JPanel(new BorderLayout());
    private final Set<Integer> rightAligned = new HashSet<>();
    private final Set<Integer> highlightedRows = new HashSet<>();

    /** @param rightAlignedColumns 오른쪽 정렬할 열 번호들 (0부터) */
    public ReadOnlyTable(String[] columns, int... rightAlignedColumns) {
        model = new DefaultTableModel(columns, 0) {
            /** 모든 칸을 수정 불가로 만든다. */
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // 보기 전용
            }
        };
        table = new JTable(model);
        UiTheme.styleTable(table);
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        for (int column : rightAlignedColumns) {
            rightAligned.add(column);
        }
        // 모든 열에 같은 그리기 규칙(정렬, 강조)을 적용한다
        for (int col = 0; col < columns.length; col++) {
            table.getColumnModel().getColumn(col).setCellRenderer(new Renderer());
        }

        // 머리글과 본문을 직접 붙이면 JScrollPane 없이 표 전체가 보인다
        view.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        view.add(table.getTableHeader(), BorderLayout.NORTH);
        view.add(table, BorderLayout.CENTER);
    }

    /** 표 내용을 통째로 바꾼다. 강조 표시는 지워진다. */
    public void setRows(List<? extends Object[]> rows) {
        model.setRowCount(0);
        highlightedRows.clear();
        rows.forEach(model::addRow);
        view.revalidate();
    }

    /** 이 줄을 강조한다 (setRows 다음에 호출) */
    public void highlightRow(int row) {
        highlightedRows.add(row);
        table.repaint();
    }

    /** 열 너비 정하기 (나머지 열은 남는 너비를 나눠 가진다) */
    public void setColumnWidth(int column, int width) {
        table.getColumnModel().getColumn(column).setPreferredWidth(width);
    }

    /** 화면에 붙일 컴포넌트 */
    public JComponent getView() {
        return view;
    }

    /** 표의 행 수를 반환한다. */
    public int getRowCount() {
        return model.getRowCount();
    }

    /** 셀 그리기 규칙: 정렬 + 강조 */
    private final class Renderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(t, value, false, false, row, column);
            setHorizontalAlignment(rightAligned.contains(column) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));   // 셀 안쪽 여백
            boolean highlighted = highlightedRows.contains(row);
            setBackground(highlighted ? UiTheme.PRIMARY_LIGHT : UiTheme.CARD);
            setFont(UiTheme.font(highlighted ? Font.BOLD : Font.PLAIN, 14));
            setForeground(UiTheme.TEXT);
            return this;
        }
    }
}
