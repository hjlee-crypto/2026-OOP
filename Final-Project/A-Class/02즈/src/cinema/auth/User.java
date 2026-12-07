package cinema.auth;

/**
 * 회원. 비밀번호는 해시 값만 보관하고(은닉성), 확인은 checkPassword()로만 할 수 있다.
 */
public class User {
    private final String id;
    private final String name;
    private final String passwordHash;

    public User(String id, String name, String passwordHash) {
        this.id = id;
        this.name = name;
        this.passwordHash = passwordHash;
    }

    /** 평문 비밀번호로 새 회원 객체를 만든다. */
    public static User create(String id, String name, String rawPassword) {
        return new User(id, name, PasswordHasher.hash(rawPassword));
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /** 저장용 해시 (파일 저장 전용) */
    String getPasswordHash() {
        return passwordHash;
    }

    public boolean checkPassword(String rawPassword) {
        return rawPassword != null && PasswordHasher.verify(rawPassword, passwordHash);
    }
}
