package Entities.Account;

// Account를 상속받는 구글 계정 클래스
public class GoogleAccount extends Account {

    // 생성자
    public GoogleAccount(String userId, String nickname) {
        super(userId, nickname);
    }

    // 계정 종류 반환
    @Override
    public String getAccountType() {
        return "Google";
    }
}