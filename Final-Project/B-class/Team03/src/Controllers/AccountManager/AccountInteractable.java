
package Controllers.AccountManager;

// 현재 플랫폼에서 생성한 자체 계정에 대해서만 수행할 수 있는 동작
public interface AccountInteractable {

    // 자체 계정 생성
    boolean createAccount(
            String id,
            String nickname,
            String password
    );

    // 현재 로그인한 계정 삭제
    boolean deleteAccount();

    // 현재 로그인한 계정의 비밀번호 변경
    boolean changePassword(String password);

}
