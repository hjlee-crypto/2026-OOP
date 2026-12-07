package subway.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import subway.domain.user.Customer;
import subway.domain.user.Guest;
import subway.exception.MemberException;
import subway.repository.MemoryUserRepository;
import subway.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberServiceTest {

    private UserRepository users;
    private MemberService memberService;

    @BeforeEach
    void setUp() {
        users = new MemoryUserRepository();
        memberService = new MemberService(users);
    }

    @Test
    @DisplayName("가입하면 신규 쿠폰 1장과 결제 수단 2개를 받고 로그인할 수 있다")
    void signUp() {
        Customer customer = memberService.signUp("park", "박고객");
        assertEquals(1, customer.getUsableCoupons().size());
        assertEquals(2, customer.getPaymentMethods().size());
        assertTrue(memberService.login("park").isPresent());
    }

    @Test
    @DisplayName("이미 있는 아이디로는 가입할 수 없다")
    void duplicateId() {
        memberService.signUp("park", "박고객");
        assertThrows(MemberException.class, () -> memberService.signUp("park", "다른사람"));
    }

    @Test
    @DisplayName("아이디 형식이 맞지 않거나 이름이 비어 있으면 가입할 수 없다")
    void invalidInput() {
        assertThrows(MemberException.class, () -> memberService.signUp("ab", "짧음"));
        assertThrows(MemberException.class, () -> memberService.signUp("한글아이디", "이름"));
        assertThrows(MemberException.class, () -> memberService.signUp("guest99", "이름"));
        assertThrows(MemberException.class, () -> memberService.signUp("valid1", " "));
    }

    @Test
    @DisplayName("비회원은 번호가 차례로 매겨지고, 카드 결제 수단 하나만 가지며 저장소에 등록되지 않는다")
    void guests() {
        Guest first = memberService.createGuest();
        Guest second = memberService.createGuest();
        assertEquals("비회원1", first.getName());
        assertEquals("비회원2", second.getName());
        assertEquals(1, first.getPaymentMethods().size());
        assertFalse(users.exists(first.getId()));
    }
}
