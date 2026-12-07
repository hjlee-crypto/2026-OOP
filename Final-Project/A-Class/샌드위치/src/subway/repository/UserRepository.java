package subway.repository;

import subway.domain.user.User;

import java.util.List;
import java.util.Optional;

/**
 * 사용자 저장소 규약. MemberService는 이 인터페이스에만 의존한다 (의존성 역전).
 */
public interface UserRepository {

    void save(User user);

    Optional<User> findById(String id);

    boolean exists(String id);

    List<User> findAll();

    /** 비회원 번호 발급 (비회원은 저장소에 등록하지 않는다) */
    int nextGuestNumber();
}
