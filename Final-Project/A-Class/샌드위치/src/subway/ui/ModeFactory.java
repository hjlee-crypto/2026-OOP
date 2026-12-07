package subway.ui;

import subway.AppContext;
import subway.domain.user.Customer;
import subway.domain.user.StoreStaff;
import subway.domain.user.UserVisitor;

/**
 * 로그인한 사용자 종류에 맞는 화면(모드)을 만든다.
 * "어떤 화면을 보여줄지"는 UI의 책임이므로 도메인(User)이 아닌 이곳에 둔다.
 * 사용 예: user.accept(new ModeFactory(context)).run();
 */
public class ModeFactory implements UserVisitor<Mode> {

    private final AppContext context;

    public ModeFactory(AppContext context) {
        this.context = context;
    }

    @Override
    public Mode visitCustomer(Customer customer) {
        return new CustomerMode(customer, context);
    }

    @Override
    public Mode visitStoreStaff(StoreStaff staff) {
        return new StoreMode(staff, context);
    }
}
