package cinema.ui;

import cinema.exception.CinemaException;
import cinema.model.Reservation;
import cinema.service.ReservationService;
import cinema.ui.design.CardPanel;
import cinema.ui.design.RoundButton;
import cinema.ui.design.Theme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * 예매 조회·취소 화면.
 * 왼쪽 목록에서 예약을 고르거나 예약번호를 직접 입력해 조회하고 취소할 수 있다.
 */
public class LookupPanel extends JPanel implements Refreshable {

    private final ReservationService reservationService;

    private final JTextField idField = new JTextField(12);
    private final JTextArea receiptArea = new JTextArea();
    private final DefaultListModel<Reservation> listModel = new DefaultListModel<>();
    private final JList<Reservation> reservationList = new JList<>(listModel);

    public LookupPanel(ReservationService reservationService) {
        this.reservationService = reservationService;

        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        add(createSearchCard(), BorderLayout.NORTH);

        JPanel body = Theme.clearPanel(new GridLayout(1, 2, 16, 0));
        body.add(createListCard());
        body.add(createReceiptCard());
        add(body, BorderLayout.CENTER);

        refresh();
    }

    private JPanel createSearchCard() {
        CardPanel card = new CardPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        card.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        Theme.styleField(idField);
        idField.setPreferredSize(new Dimension(180, 36));
        RoundButton findButton = RoundButton.primary("조회");
        RoundButton cancelButton = RoundButton.danger("예매 취소");

        card.add(Theme.title("예약번호", 15));
        card.add(idField);
        card.add(findButton);
        card.add(cancelButton);
        card.add(Theme.caption("예) R0001  ·  목록에서 선택해도 됩니다"));

        findButton.addActionListener(e -> find());
        idField.addActionListener(e -> find());       // 입력칸에서 Enter
        cancelButton.addActionListener(e -> cancel());
        return card;
    }

    private JPanel createListCard() {
        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.add(Theme.title("전체 예약", 17), BorderLayout.NORTH);

        reservationList.setOpaque(false);
        // 목록 한 줄을 어떻게 그릴지 정한다. ListCellRenderer는 메소드가 하나인 인터페이스라 람다로 구현 가능
        reservationList.setCellRenderer((list, reservation, index, selected, focused) -> {
            JPanel row = new JPanel(new BorderLayout(0, 2));
            row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            row.setBackground(selected ? Theme.SELECTED_ROW : Theme.CARD);
            JLabel top = Theme.title(reservation.getId() + "   " + reservation.getScreening().getMovie().getTitle(), 14);
            JLabel bottom = Theme.caption(String.format("%s %s  ·  %d매  ·  %,d원",
                    reservation.getScreening().getStartTime(), reservation.getScreening().getScreenType(),
                    reservation.getTicketCount(), reservation.getTotalPrice()));
            row.add(top, BorderLayout.NORTH);
            row.add(bottom, BorderLayout.SOUTH);
            return row;
        });
        reservationList.addListSelectionListener(e -> {
            Reservation selected = reservationList.getSelectedValue();
            if (selected != null) {
                idField.setText(selected.getId());
                receiptArea.setText(selected.toReceipt());
            }
        });
        card.add(Theme.scroll(reservationList), BorderLayout.CENTER);
        return card;
    }

    private JPanel createReceiptCard() {
        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.add(Theme.title("예약 상세", 17), BorderLayout.NORTH);
        receiptArea.setEditable(false);
        receiptArea.setOpaque(false);
        receiptArea.setFont(Theme.font(Font.PLAIN, 14));
        receiptArea.setForeground(Theme.TEXT);
        card.add(Theme.scroll(receiptArea), BorderLayout.CENTER);
        return card;
    }

    private void find() {
        try {
            Reservation reservation = reservationService.findReservation(idField.getText());
            reservationList.setSelectedValue(reservation, true);
            receiptArea.setText(reservation.toReceipt());
        } catch (CinemaException ex) {
            receiptArea.setText("");
            Theme.showMessage(this, ex.getMessage());
        }
    }

    private void cancel() {
        try {
            Reservation reservation = reservationService.findReservation(idField.getText());
            int answer = JOptionPane.showConfirmDialog(this,
                    reservation.getId() + " 예매를 취소할까요?\n" + reservation,
                    "예매 취소", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                reservationService.cancel(reservation.getId());
                idField.setText("");
                refresh();
                receiptArea.setText("[취소 완료]\n\n" + reservation.toReceipt());
            }
        } catch (CinemaException ex) {
            Theme.showMessage(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        listModel.clear();
        reservationService.getAllReservations().forEach(listModel::addElement);
        receiptArea.setText(listModel.isEmpty() ? "예약 내역이 없습니다." : "왼쪽 목록에서 예약을 선택하세요.");
    }
}
