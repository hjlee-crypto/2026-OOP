package airline.repository;

import airline.domain.user.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** 메모리(Map)에 회원을 저장하는 구현. 프로그램을 끄면 사라진다. */
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> users = new HashMap<>();

    /** 사용자를 아이디를 키로 저장한다. */
    @Override
    public void save(User user) {
        users.put(user.getUsername(), user);
    }

    /** 아이디로 사용자를 찾는다. */
    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    /** 해당 아이디가 이미 가입되어 있는지 확인한다. */
    @Override
    public boolean exists(String username) {
        return users.containsKey(username);
    }
}
