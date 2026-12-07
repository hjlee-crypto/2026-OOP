package cinema.ui.gui;

import cinema.auth.User;
import cinema.exception.CinemaException;

import javax.swing.*;
import java.awt.*;

/** 회원가입 화면. 아이디 규칙/비밀번호 규칙 검사는 UserService 가 하고 오류 문구만 보여준다. */
final class SignUpPanel extends JPanel {
    private final AppRoot app;
    private final JTextField nameField = Theme.field(new JTextField());
    private final JTextField idField = Theme.field(new JTextField());
    private final JPasswordField pwField = Theme.field(new JPasswordField());
    private final JPasswordField confirmField = Theme.field(new JPasswordField());
    private final JLabel error = Theme.label(" ", Font.PLAIN, 13, Theme.ERROR);

    SignUpPanel(AppRoot app) {
        super(new BorderLayout());
        this.app = app;
        setOpaque(false);
        add(new AuthLayout(app, buildCard()), BorderLayout.CENTER);
        SwingUtilities.invokeLater(nameField::requestFocusInWindow);
    }

    private JComponent buildCard() {
        Card card = new Card(Theme.PANEL, 22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 36, 26, 36));
        card.setPreferredSize(new Dimension(410, 640));

        card.add(AuthLayout.logo());
        JLabel sub = Theme.label("회원가입", Font.PLAIN, 14, Theme.DIM);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sub);

        card.add(AuthLayout.caption("이름"));
        card.add(nameField);
        card.add(AuthLayout.caption("아이디 (영문 소문자·숫자·_ 4~16자)"));
        card.add(idField);
        card.add(AuthLayout.caption("비밀번호 (영문+숫자 6자 이상)"));
        card.add(pwField);
        card.add(AuthLayout.caption("비밀번호 확인"));
        card.add(confirmField);

        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        error.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        card.add(error);

        RoundedButton join = new RoundedButton("가입하기", RoundedButton.Kind.PRIMARY).pad(20, 12);
        card.add(Theme.fill(join));
        card.add(Box.createVerticalStrut(10));
        RoundedButton back = new RoundedButton("로그인 화면으로", RoundedButton.Kind.SECONDARY).pad(20, 11);
        card.add(Theme.fill(back));
        card.add(Box.createVerticalGlue());

        nameField.addActionListener(e -> idField.requestFocusInWindow());
        idField.addActionListener(e -> pwField.requestFocusInWindow());
        pwField.addActionListener(e -> confirmField.requestFocusInWindow());
        confirmField.addActionListener(e -> submit());
        join.addActionListener(e -> submit());
        back.addActionListener(e -> app.showLogin(""));
        return card;
    }

    private void submit() {
        try {
            User user = app.users().register(idField.getText(), new String(pwField.getPassword()),
                    new String(confirmField.getPassword()), nameField.getText());
            Theme.info(this, "회원가입 완료", user.getName() + "님, 가입되었습니다.\n로그인해 주세요.");
            app.showLogin(user.getId());
        } catch (CinemaException ex) {
            error.setText(ex.getMessage());
        }
    }
}
