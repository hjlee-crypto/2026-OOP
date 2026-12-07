package subway.repository;

import subway.domain.user.User;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** 메모리에 사용자를 보관하는 저장소 구현. DataStore가 통째로 파일에 저장한다. */
public class MemoryUserRepository implements UserRepository, Serializable {

    private final Map<String, User> users = new LinkedHashMap<>();
    private int guestSequence = 0;

    @Override
    public void save(User user) {
        users.put(user.getId(), user);
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public boolean exists(String id) {
        return users.containsKey(id);
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(users.values());
    }

    @Override
    public int nextGuestNumber() {
        return ++guestSequence;
    }
}
