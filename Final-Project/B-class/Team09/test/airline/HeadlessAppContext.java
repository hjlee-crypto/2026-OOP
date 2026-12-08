package airline;

import airline.domain.user.User;
import airline.service.AppServices;
import airline.service.BookingService;
import airline.service.FlightSearchService;
import airline.ui.AppContext;
import airline.ui.BookingSession;
import airline.ui.Screen;
import airline.util.AppClock;

import java.util.ArrayList;
import java.util.List;

/**
 * 화면 없이 페이지를 시험하기 위한 AppContext (MainFrame 대신 넣는다).
 * navigate()가 불리면 이동하는 대신 기록만 해 두므로, 테스트에서 "어디로 가려 했는지" 확인할 수 있다.
 */
public final class HeadlessAppContext implements AppContext {

    private final AppServices services;
    private final User user;
    private final BookingSession session;
    public final List<Screen> navigations = new ArrayList<>();

    /** 공용 서비스, 로그인 사용자, 세션으로 테스트용 문맥을 만든다. */
    public HeadlessAppContext(AppServices services, User user, BookingSession session) {
        this.services = services;
        this.user = user;
        this.session = session;
    }

    /** 항공권 검색 서비스를 반환한다. */
    @Override
    public FlightSearchService getSearchService() {
        return services.search();
    }

    /** 예약 서비스를 반환한다. */
    @Override
    public BookingService getBookingService() {
        return services.booking();
    }

    /** 테스트용 고정 시계를 반환한다. */
    @Override
    public AppClock getClock() {
        return services.clock();
    }

    /** 테스트 세션을 반환한다. */
    @Override
    public BookingSession getSession() {
        return session;
    }

    /** 테스트 사용자를 반환한다. */
    @Override
    public User getCurrentUser() {
        return user;
    }

    /** 화면을 옮기지 않고 이동 요청만 기록한다. */
    @Override
    public void navigate(Screen screen) {
        navigations.add(screen);
    }

    /** 세션을 비우고 검색 화면 이동 요청을 기록한다. */
    @Override
    public void startNewBooking() {
        session.reset();
        navigations.add(Screen.SEARCH);
    }
}
