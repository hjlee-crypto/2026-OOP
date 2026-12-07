package cinema.ui.gui;

import cinema.auth.User;
import cinema.exception.CinemaException;

import javax.swing.*;
import java.awt.*;

/** 로그인 화면. 검증과 인증은 UserService 가 하고, 이 클래스는 입력/출력만 담당한다. */
final class LoginPanel extends JPanel {
    private final AppRoot app;
    private final JTextField idField = Theme.field(new JTextField());
    private final JPasswordField pwField = Theme.field(new JPasswordField());
    private final JLabel error = Theme.label(" ", Font.PLAIN, 13, Theme.ERROR);

    LoginPanel(AppRoot app, String prefillId) {
        super(new BorderLayout());
        this.app = app;
        setOpaque(false);
        add(new AuthLayout(app, buildCard()), BorderLayout.CENTER);

        idField.setText(prefillId == null ? "" : prefillId);
        SwingUtilities.invokeLater(() -> (idField.getText().isEmpty() ? idField : pwField).requestFocusInWindow());
    }

    private JComponent buildCard() {
        Card card = new Card(Theme.PANEL, 22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(34, 36, 30, 36));
        card.setPreferredSize(new Dimension(410, 520));

        card.add(AuthLayout.logo());
        JLabel sub = Theme.label("영화 예매 시스템에 로그인하세요", Font.PLAIN, 14, Theme.DIM);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sub);
        card.add(Box.createVerticalStrut(18));

        card.add(AuthLayout.caption("아이디"));
        card.add(idField);
        card.add(AuthLayout.caption("비밀번호"));
        card.add(pwField);

        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        error.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        card.add(error);

        RoundedButton login = new RoundedButton("로그인", RoundedButton.Kind.PRIMARY).pad(20, 12);
        card.add(Theme.fill(login));
        card.add(Box.createVerticalStrut(22));

        JLabel ask = Theme.label("아직 회원이 아니신가요?", Font.PLAIN, 13, Theme.DIM);
        ask.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(ask);
        card.add(Box.createVerticalStrut(8));
        RoundedButton signUp = new RoundedButton("회원가입", RoundedButton.Kind.SECONDARY).pad(20, 11);
        card.add(Theme.fill(signUp));
        card.add(Box.createVerticalGlue());

        idField.addActionListener(e -> pwField.requestFocusInWindow());
        pwField.addActionListener(e -> submit());
        login.addActionListener(e -> submit());
        signUp.addActionListener(e -> app.showSignUp());
        return card;
    }

    private void submit() {
        try {
            User user = app.users().login(idField.getText(), new String(pwField.getPassword()));
            app.onLogin(user);
        } catch (CinemaException ex) {
            error.setText(ex.getMessage());
            pwField.setText("");
        }
    }
}
