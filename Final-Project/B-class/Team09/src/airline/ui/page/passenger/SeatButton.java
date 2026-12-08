package airline.ui.page.passenger;

import airline.domain.passenger.Passenger;
import airline.domain.seat.CabinClass;
import airline.domain.seat.Seat;
import airline.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/**
 * [B 담당] 좌석 배치도의 좌석 버튼 하나.
 * 좌석 객체를 private 필드로 갖고, 좌석 상태를 보고 자기 색과 글자를 스스로 정한다 (캡슐화).
 *
 * 설계 개선
 *   초기 설계 버전: SeatPage 안의 내부 클래스였고, 비상구석 여부를 instanceof ExitRowSeat로 직접 검사했다.
 *   최종 버전: 별도 파일로 분리하고, 좌석 종류 대신 좌석 객체에게 추가 요금(getExtraFee())을 묻는다.
 *             ExitRowSeat가 getExtraFee()를 재정의하므로 다형성으로 구분되고,
 *             나중에 유료 좌석 종류가 늘어도 이 버튼 코드는 바뀌지 않는다 (개방-폐쇄 원칙).
 */
class SeatButton extends JButton {

    /** 이 버튼이 나타내는 좌석 */
    private final Seat seat;

    /**
     * 좌석 하나에 대한 버튼을 만든다. 버튼 글자는 좌석 코드(예: 12C)다.
     * @param seat 표시할 좌석
     */
    SeatButton(Seat seat) {
        this.seat = seat;
        setText(seat.getCode());
        setPreferredSize(new Dimension(48, 32));
        setFont(UiTheme.font(Font.BOLD, 11));
        setFocusPainted(false);
        setOpaque(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** 이 버튼의 좌석 */
    Seat getSeat() {
        return seat;
    }

    /**
     * 좌석 상태에 맞게 색을 바꾼다. 판단 순서:
     *   1) 이미 예약이 끝난 좌석          → 회색
     *   2) 예약한 등급과 다른 등급 좌석   → 연회색 (선택 불가)
     *   3) 이번 예약의 승객이 고른 좌석   → 파랑 (지금 고르는 승객이면 밝은 파랑)
     *   4) 추가 요금이 있는 좌석          → 주황 (비상구석)
     *   5) 그 밖의 빈 좌석                → 흰색
     * @param cabin        이번 예약의 좌석 등급
     * @param occupant     이번 예약에서 이 좌석을 고른 승객 (없으면 null)
     * @param activeChosen 지금 고르는 승객이 고른 좌석이면 true
     */
    void updateAppearance(CabinClass cabin, Passenger occupant, boolean activeChosen) {
        if (!seat.isAvailable()) {
            paint(UiTheme.SEAT_TAKEN, UiTheme.MUTED, UiTheme.SEAT_TAKEN);
        } else if (seat.getCabin() != cabin) {
            paint(UiTheme.SEAT_OTHER_CABIN, UiTheme.MUTED, UiTheme.BORDER);
        } else if (occupant != null) {
            paint(activeChosen ? UiTheme.PRIMARY : UiTheme.PRIMARY_DARK, Color.WHITE, UiTheme.PRIMARY_DARK);
        } else if (seat.getExtraFee() > 0) {
            paint(UiTheme.SEAT_EXIT, UiTheme.WARNING, UiTheme.WARNING);
        } else {
            paint(Color.WHITE, UiTheme.TEXT, UiTheme.BORDER);
        }
    }

    /** 배경색·글자색·테두리색을 한 번에 지정한다. */
    private void paint(Color background, Color foreground, Color border) {
        setBackground(background);
        setForeground(foreground);
        setBorder(BorderFactory.createLineBorder(border));
    }
}
