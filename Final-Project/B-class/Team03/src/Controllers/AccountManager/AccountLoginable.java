
package Controllers.AccountManager;

public interface AccountLoginable {

    // 로그인을 시도합니다.
    // 성공하면 true, 실패하면 false를 반환합니다.
    boolean logIn(String id, String password);

    // 로그아웃을 시도합니다.
    boolean logOut();

    // 현재 로그인 여부를 반환합니다.
    boolean isLogIn();

}
