package subway.service;

import subway.domain.discount.Coupon;
import subway.domain.discount.RateCoupon;
import subway.domain.payment.CardPayment;
import subway.domain.payment.MobilePayment;
import subway.domain.user.Customer;
import subway.domain.user.Guest;
import subway.domain.user.Member;
import subway.domain.user.User;
import subway.exception.MemberException;
import subway.repository.UserRepository;

import java.util.Optional;

/** 로그인, 회원가입, 비회원 생성 */
public class MemberService {

    private static final String ID_PATTERN = "[a-zA-Z0-9]{3,12}";

    private final UserRepository userRepository;

    public MemberService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> login(String id) {
        return userRepository.findById(id);
    }

    /** 회원가입: 신규 가입 쿠폰과 기본 결제 수단을 지급한다 */
    public Member signUp(String id, String name) {
        if (id == null || !id.matches(ID_PATTERN)) {
            throw new MemberException("아이디는 영문·숫자 3~12자여야 합니다.");
        }
        if (id.startsWith("guest")) {
            throw new MemberException("'guest'로 시작하는 아이디는 사용할 수 없습니다.");
        }
        if (userRepository.exists(id)) {
            throw new MemberException("이미 사용 중인 아이디입니다: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new MemberException("이름을 입력해 주세요.");
        }
        Member member = new Member(id, name.trim(), 0);
        member.issueCoupon(welcomeCoupon());
        giveDefaultPaymentMethods(member);
        userRepository.save(member);
        return member;
    }

    /** 비회원: 카드 결제만 가능하고 저장소에 등록하지 않는다 */
    public Guest createGuest() {
        Guest guest = new Guest(userRepository.nextGuestNumber());
        guest.addPaymentMethod(new CardPayment("0000", 300_000));
        return guest;
    }

    public static Coupon welcomeCoupon() {
        return new Coupon(new RateCoupon("신규 가입 10% 할인 쿠폰 (최대 2,000원)", 10, 2_000));
    }

    /** 회원 기본 결제 수단 (시연용 한도·잔액) */
    public static void giveDefaultPaymentMethods(Customer customer) {
        customer.addPaymentMethod(new CardPayment("1234", 300_000));
        customer.addPaymentMethod(new MobilePayment("서브웨이페이", 10_000));
    }
}
