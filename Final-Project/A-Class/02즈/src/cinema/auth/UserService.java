package cinema.auth;

import cinema.exception.DuplicateUserException;
import cinema.exception.InvalidUserInputException;
import cinema.exception.LoginFailedException;

import java.util.Locale;
import java.util.regex.Pattern;

/** 회원가입/로그인 업무. 저장 방식은 UserRepository에 위임한다. */
public class UserService {
    private static final Pattern ID = Pattern.compile("[a-z0-9_]{4,16}");
    private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N} ]{1,20}");

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User register(String id, String password, String passwordConfirm, String name) {
        String userId = normalize(id);
        if (!ID.matcher(userId).matches()) {
            throw new InvalidUserInputException("아이디는 영문 소문자, 숫자, _ 로 4~16자여야 합니다.");
        }
        if (name == null || !NAME.matcher(name.trim()).matches()) {
            throw new InvalidUserInputException("이름은 1~20자의 글자로 입력하세요.");
        }
        if (!isValidPassword(password)) {
            throw new InvalidUserInputException("비밀번호는 6~30자이며 영문과 숫자를 모두 포함해야 합니다.");
        }
        if (!password.equals(passwordConfirm)) {
            throw new InvalidUserInputException("비밀번호 확인이 일치하지 않습니다.");
        }
        if (repository.findById(userId).isPresent()) {
            throw new DuplicateUserException(userId);
        }
        User user = User.create(userId, name.trim(), password);
        repository.save(user);
        return user;
    }

    public User login(String id, String password) {
        User user = repository.findById(normalize(id)).orElseThrow(LoginFailedException::new);
        if (!user.checkPassword(password)) {
            throw new LoginFailedException();
        }
        return user;
    }

    private static String normalize(String id) {
        return id == null ? "" : id.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean isValidPassword(String pw) {
        if (pw == null || pw.length() < 6 || pw.length() > 30) {
            return false;
        }
        boolean letter = false;
        boolean digit = false;
        for (char ch : pw.toCharArray()) {
            if (Character.isWhitespace(ch)) {
                return false;
            }
            letter |= Character.isLetter(ch);
            digit |= Character.isDigit(ch);
        }
        return letter && digit;
    }
}
