package Entities.Account;

// Account를 상속받는 자체 회원가입 계정 클래스
public class OurAccount extends Account {

    // 비밀번호 해시값
    private String passwordHash;

    // 생성자
    public OurAccount(String userId, String nickname,
                      String passwordHash) {
        super(userId, nickname);
        this.passwordHash = passwordHash;
    }

    // 비밀번호 해시값 변경
    public void setPasswordHash(String passwordHash) {
        if (passwordHash != null && !passwordHash.isBlank())
            this.passwordHash = passwordHash;
    }

    // 비밀번호 해시값 반환
    public String getPasswordHash() {
        return passwordHash;
    }

    // 계정 종류 반환
    @Override
    public String getAccountType() {
        return "Our";
    }
}