package cinema.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/** salt + SHA-256 반복 해시. 비밀번호 원문은 어디에도 저장하지 않고 "salt$해시" 문자열만 보관한다. */
public final class PasswordHasher {
    private static final int ITERATIONS = 20_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    public static String hash(String rawPassword) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + "$" + digest(rawPassword, salt);
    }

    public static boolean verify(String rawPassword, String stored) {
        if (rawPassword == null || stored == null) {
            return false;
        }
        int sep = stored.indexOf('$');
        if (sep < 0) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(stored.substring(0, sep));
            byte[] expected = stored.substring(sep + 1).getBytes(StandardCharsets.UTF_8);
            byte[] actual = digest(rawPassword, salt).getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(actual, expected);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static String digest(String rawPassword, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] current = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            for (int i = 0; i < ITERATIONS; i++) {
                md.reset();
                md.update(current);
                md.update(salt);
                current = md.digest();
            }
            return Base64.getEncoder().encodeToString(current);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256을 사용할 수 없습니다.", e);
        }
    }
}
