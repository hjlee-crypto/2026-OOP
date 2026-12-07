package cinema.auth;

import java.util.Optional;

/** 회원 저장소 규약. 저장 방식(메모리/파일/DB)이 바뀌어도 UserService는 수정하지 않는다. */
public interface UserRepository {
    Optional<User> findById(String id);

    void save(User user);
}
