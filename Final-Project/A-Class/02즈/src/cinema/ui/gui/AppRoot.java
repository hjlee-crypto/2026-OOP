package cinema.ui.gui;

import cinema.auth.User;
import cinema.auth.UserService;
import cinema.model.Movie;
import cinema.model.Showtime;
import cinema.service.CinemaCatalog;
import cinema.service.ReservationService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 앱 전체 화면(로그인 / 회원가입 / 메인)과 화면 전환을 맡는 최상위 패널.
 * 서비스 객체를 한곳에서 들고 있다가 각 화면에 건네준다 (화면끼리 서로 직접 알지 못한다).
 */
final class AppRoot extends JPanel {
    private final UserService users;
    private final CinemaCatalog catalog;
    private final ReservationService reservations;
    private final Supplier<LocalDateTime> clock;

    private final CardLayout rootLayout = new CardLayout();
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);
    private final Map<String, Component> rootCards = new HashMap<>();
    private final Map<String, Component> contentCards = new HashMap<>();

    private final RoundedButton navMovies = new RoundedButton("영화 예매", RoundedButton.Kind.GHOST).pad(12, 10);
    private final RoundedButton navReservations = new RoundedButton("예매 내역", RoundedButton.Kind.GHOST).pad(12, 10);
    private final JLabel userLabel = Theme.label("", Font.PLAIN, 14, Theme.TEXT);
    private User current;

    AppRoot(UserService users, CinemaCatalog catalog, ReservationService reservations,
            Supplier<LocalDateTime> clock) {
        super(null);
        this.users = users;
        this.catalog = catalog;
        this.reservations = reservations;
        this.clock = clock;
        setLayout(rootLayout);

        content.setBackground(Theme.BG);
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG);
        main.add(buildHeader(), BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        swap(this, rootLayout, rootCards, "main", main);

        showLogin("");
    }

    // ---------- 서비스 접근 ----------

    UserService users() {
        return users;
    }

    CinemaCatalog catalog() {
        return catalog;
    }

    ReservationService reservations() {
        return reservations;
    }

    /** 로그인한 회원 (메인 화면에서만 호출) */
    User user() {
        return current;
    }

    LocalDateTime now() {
        return clock.get();
    }

    // ---------- 화면 전환 ----------

    void showLogin(String prefillId) {
        swap(this, rootLayout, rootCards, "login", new LoginPanel(this, prefillId));
    }

    void showSignUp() {
        swap(this, rootLayout, rootCards, "signup", new SignUpPanel(this));
    }

    void onLogin(User user) {
        current = user;
        userLabel.setText(user.getName() + " 님");
        showMovies();
        rootLayout.show(this, "main");
    }

    void logout() {
        current = null;
        showLogin("");
    }

    void showMovies() {
        setTab(navMovies);
        swapContent("movies", new MovieListPanel(this));
    }

    void showMovie(Movie movie) {
        setTab(navMovies);
        swapContent("detail", new MovieDetailPanel(this, movie));
    }

    void showBooking(Showtime showtime) {
        setTab(navMovies);
        swapContent("booking", new BookingPanel(this, showtime));
    }

    void showReservations() {
        setTab(navReservations);
        swapContent("reservations", new MyReservationsPanel(this));
    }

    private void swapContent(String name, Component panel) {
        swap(content, contentLayout, contentCards, name, panel);
    }

    private static void swap(JPanel host, CardLayout layout, Map<String, Component> registry,
                             String name, Component panel) {
        Component old = registry.put(name, panel);
        if (old != null) {
            host.remove(old);
        }
        host.add(panel, name);
        layout.show(host, name);
        host.revalidate();
        host.repaint();
    }

    private void setTab(RoundedButton active) {
        navMovies.setActive(active == navMovies);
        navReservations.setActive(active == navReservations);
    }

    private JComponent buildHeader() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.HEADER);
        bar.setBorder(BorderFactory.createEmptyBorder(8, 28, 4, 28));

        JPanel leftSide = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 0));
        leftSide.setOpaque(false);
        JLabel logo = new JLabel("<html><span style='color:#e5383b'>CINE</span>MA</html>");
        logo.setFont(Theme.font(Font.BOLD, 24));
        logo.setForeground(Color.WHITE);
        leftSide.add(logo);
        leftSide.add(navMovies);
        leftSide.add(navReservations);
        bar.add(leftSide, BorderLayout.WEST);

        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        rightSide.setOpaque(false);
        RoundedButton logout = new RoundedButton("로그아웃", RoundedButton.Kind.SECONDARY).pad(14, 7);
        logout.addActionListener(e -> logout());
        rightSide.add(userLabel);
        rightSide.add(logout);
        bar.add(rightSide, BorderLayout.EAST);

        navMovies.addActionListener(e -> showMovies());
        navReservations.addActionListener(e -> showReservations());
        return bar;
    }
}
