
package Controllers.AccountManager;

import Controllers.DataManager.AccountDataManager;

import Entities.Account.GoogleAccount;

public class GoogleAccountManager
        extends CommonAccountManager<GoogleAccount> {

    public GoogleAccountManager(
            AccountDataManager<GoogleAccount> accountDataManager) {

        super(accountDataManager);
    }

    // 외부 플랫폼 계정
    @Override
    public boolean isPlatformAccount() {
        return false;
    }

    // Google 인증 연동 전까지 로그인 불가
    @Override
    public boolean logIn(String id, String password) {

        printInformation(
                "Google authentication is not implemented."
        );

        return false;
    }
}
