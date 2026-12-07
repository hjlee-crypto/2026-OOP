package cinema.ui.gui;

import cinema.auth.FileUserRepository;
import cinema.auth.UserService;
import cinema.pricing.ChildDiscount;
import cinema.pricing.MorningDiscount;
import cinema.pricing.NightDiscount;
import cinema.pricing.PriceCalculator;
import cinema.pricing.SeniorDiscount;
import cinema.pricing.TeenDiscount;
import cinema.pricing.TimeBasedRefundPolicy;
import cinema.service.CinemaCatalog;
import cinema.service.ReservationService;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * GUI 실행 진입점. 객체를 조립(의존성 주입)해서 화면을 띄운다.
 * 회원 정보는 홈 폴더의 .cinema-reservation/users.txt 에 저장되어 프로그램을 다시 켜도 유지된다.
 */
public final class GuiApp {
    private GuiApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.installDefaults();

            Path userFile = Path.of(System.getProperty("user.home"), ".cinema-reservation", "users.txt");
            UserService users = new UserService(new FileUserRepository(userFile));
            CinemaCatalog catalog = CinemaCatalog.withSampleData(LocalDate.now(), 5);
            PriceCalculator calculator = new PriceCalculator(List.of(
                    new MorningDiscount(), new NightDiscount(), new ChildDiscount(), new TeenDiscount(), new SeniorDiscount()));
            ReservationService reservations =
                    new ReservationService(calculator, new TimeBasedRefundPolicy(), LocalDateTime::now);

            JFrame frame = new JFrame("CINEMA - 영화 예매");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(new AppRoot(users, catalog, reservations, LocalDateTime::now));
            frame.setSize(1260, 860);
            frame.setMinimumSize(new Dimension(1200, 780));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
