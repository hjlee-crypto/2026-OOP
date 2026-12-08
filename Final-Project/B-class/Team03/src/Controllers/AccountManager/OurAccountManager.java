
package Controllers.AccountManager;

import Controllers.DataManager.AccountDataManager;

import Entities.Account.OurAccount;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.security.SecureRandom;
import java.security.MessageDigest;

import java.util.Base64;

public class OurAccountManager
        extends CommonAccountManager<OurAccount>
        implements AccountInteractable {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    private final SecureRandom random = new SecureRandom();

    public OurAccountManager(
            AccountDataManager<OurAccount> accountDataManager) {

        super(accountDataManager);
    }

    // 자체 플랫폼 계정 여부
    @Override
    public boolean isPlatformAccount() {
        return true;
    }

    // 비밀번호 해시 생성
    private String hashPassword(String password) {

        byte[] salt = new byte[16];
        random.nextBytes(salt);

        try {
            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    ITERATIONS,
                    KEY_LENGTH
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash = factory.generateSecret(spec).getEncoded();

            spec.clearPassword();

            return Base64.getEncoder().encodeToString(salt)
                    + ":"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            printErrorLog("Password hashing failed.");
            return null;
        }
    }

    // 비밀번호 검증
    private boolean verifyPassword(
            String password,
            String passwordHash) {

        if (password == null || passwordHash == null)
            return false;

        try {
            String[] parts = passwordHash.split(":");

            if (parts.length != 2)
                return false;

            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    ITERATIONS,
                    KEY_LENGTH
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] actualHash = factory.generateSecret(spec).getEncoded();

            spec.clearPassword();

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } catch (Exception e) {
            return false;
        }
    }

    // 계정 생성
    @Override
    public boolean createAccount(
            String id,
            String nickname,
            String password) {

        if (id == null || id.isBlank()
                || nickname == null || nickname.isBlank()
                || password == null || password.isBlank()) {

            printErrorLog("Invalid account information.");
            return false;
        }

        // 이미 사용 중인 ID인지 확인
        if (accountDataManager.containsAccount(id)) {
            printErrorLog("Account ID already exists.");
            return false;
        }

        // 비밀번호 해시 생성
        String passwordHash = hashPassword(password);

        if (passwordHash == null)
            return false;

        OurAccount newAccount =
                new OurAccount(id, nickname, passwordHash);

        boolean result = accountDataManager.addAccount(newAccount);

        if (result)
            printLog("Account created: " + id);

        return result;
    }

    // 로그인
    @Override
    public boolean logIn(String id, String password) {

        if (isLogIn()) {
            printErrorLog("Already logged in.");
            return false;
        }

        if (id == null || password == null)
            return false;

        // DataManager에서 계정 조회
        OurAccount target = accountDataManager.getAccount(id);

        if (target == null) {
            printErrorLog("Account not found.");
            return false;
        }

        // 비밀번호 검증
        if (!verifyPassword(password, target.getPasswordHash())) {
            printErrorLog("Incorrect password.");
            return false;
        }

        // 로그인 성공
        account = target;

        printLog("Login successful: " + id);

        return true;
    }

    // 계정 삭제
    @Override
    public boolean deleteAccount() {

        if (!isLogIn() || !isPlatformAccount())
            return false;

        String id = account.getId();

        // DataManager에서 계정 삭제
        boolean result = accountDataManager.removeAccount(id);

        if (result) {
            account = null;
            printLog("Account deleted: " + id);
        }

        return result;
    }

    // 비밀번호 변경
    @Override
    public boolean changePassword(String password) {

        if (!isLogIn() || !isPlatformAccount())
            return false;

        if (password == null || password.isBlank())
            return false;

        String passwordHash = hashPassword(password);

        if (passwordHash == null)
            return false;

        account.setPasswordHash(passwordHash);

        printLog("Password changed: " + account.getId());

        return true;
    }
}
