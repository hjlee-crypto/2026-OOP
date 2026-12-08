package airline.domain.user;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 회원 한 명.
 *
 * [은닉성] 비밀번호 원문은 어디에도 저장하지 않는다. 해시만 private으로 가지고 있고,
 *         밖에서는 checkPassword()로 "맞는지"만 물어볼 수 있다.
 */
public final class User {

    private final String username;
    private final PasswordHasher.HashedPassword password;
    private final LocalDateTime joinedAt;

    /** 아이디, 해시된 비밀번호, 가입 시각으로 사용자를 만든다. */
    public User(String username, PasswordHasher.HashedPassword password, LocalDateTime joinedAt) {
        this.username = Objects.requireNonNull(username);
        this.password = Objects.requireNonNull(password);
        this.joinedAt = Objects.requireNonNull(joinedAt);
    }

    /** 입력한 비밀번호가 맞는지 확인한다. 비밀번호 자체를 꺼내 주는 메서드는 두지 않는다 (은닉성). */
    public boolean checkPassword(String rawPassword, PasswordHasher hasher) {
        return hasher.matches(rawPassword, password);
    }

    /** 로그인 아이디 (소문자로 저장) */
    public String getUsername() {
        return username;
    }

    /** 가입 시각을 반환한다. */
    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    /** 아이디가 같으면 같은 사용자로 본다. */
    @Override
    public boolean equals(Object o) {
        return o instanceof User other && username.equals(other.username);
    }

    /** equals와 같은 기준(아이디)으로 해시값을 만든다. */
    @Override
    public int hashCode() {
        return username.hashCode();
    }

    /** 아이디를 문자열로 반환한다. */
    @Override
    public String toString() {
        return username;
    }
}
