package subway;

import subway.domain.menu.MenuCatalog;
import subway.exception.DataStoreException;
import subway.repository.DataStore;
import subway.repository.MemoryOrderRepository;
import subway.repository.MemoryUserRepository;
import subway.service.MemberService;
import subway.service.OrderService;
import subway.ui.ConsoleInput;

/**
 * 앱 전체에서 공유하는 객체 묶음. 고객 모드와 매장 모드가 같은 주문 데이터를 본다.
 * 시작할 때 저장 파일이 있으면 불러오고, 없으면 시연용 초기 데이터(DemoData)로 시작한다.
 * 어떤 구체 클래스(메모리 저장소 등)를 쓸지 정하는 곳은 여기 한 곳뿐이고,
 * 서비스들은 인터페이스만 받아서 쓴다 (의존성 주입).
 */
public class AppContext {

    private final ConsoleInput input;
    private final MenuCatalog catalog;
    private final MemoryUserRepository userRepository;
    private final MemoryOrderRepository orderRepository;
    private final OrderService orderService;
    private final MemberService memberService;
    private final DataStore dataStore;

    public AppContext(ConsoleInput input, MenuCatalog catalog, MemoryUserRepository userRepository,
                      MemoryOrderRepository orderRepository, DataStore dataStore) {
        this.input = input;
        this.catalog = catalog;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderService = new OrderService(orderRepository);
        this.memberService = new MemberService(userRepository);
        this.dataStore = dataStore;
    }

    public static AppContext create(ConsoleInput input, DataStore dataStore) {
        MenuCatalog catalog = DemoData.menu();
        try {
            var saved = dataStore.load();
            if (saved.isPresent()) {
                System.out.println("저장된 데이터를 불러왔습니다. (" + dataStore.getFile().getFileName() + ")");
                return new AppContext(input, catalog, saved.get().users(), saved.get().orders(), dataStore);
            }
        } catch (DataStoreException e) {
            System.out.println("※ " + e.getMessage() + " → 시연용 초기 데이터로 시작합니다.");
        }
        MemoryUserRepository users = new MemoryUserRepository();
        DemoData.users().forEach(users::save);
        return new AppContext(input, catalog, users, new MemoryOrderRepository(), dataStore);
    }

    /** 현재 사용자·주문 데이터를 파일에 저장. 실패해도 프로그램은 계속 동작한다. */
    public void save() {
        try {
            dataStore.save(userRepository, orderRepository);
        } catch (DataStoreException e) {
            System.out.println("※ " + e.getMessage());
        }
    }

    public ConsoleInput getInput() {
        return input;
    }

    public MenuCatalog getCatalog() {
        return catalog;
    }

    public OrderService getOrderService() {
        return orderService;
    }

    public MemberService getMemberService() {
        return memberService;
    }
}
