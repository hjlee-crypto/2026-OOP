
package Controllers.AccountManager;

import Controllers.LogPrintable;
import Controllers.DataManager.AccountDataManager;

import Entities.Account.Account;

public abstract class CommonAccountManager<AccountType extends Account>
        implements LogPrintable, AccountLoginable {

    // 현재 로그인한 계정
    protected AccountType account;

    // 플랫폼에 등록된 계정 데이터 관리 객체
    protected final AccountDataManager<AccountType> accountDataManager;

    public CommonAccountManager(
            AccountDataManager<AccountType> accountDataManager) {

        this.accountDataManager = accountDataManager;
        this.account = null;
    }

    // 현재 로그인한 계정 반환
    public AccountType getCurrentAccount() {
        return account;
    }

    // ID를 이용한 계정 조회
    public AccountType getAccount(String id) {
        return accountDataManager.getAccount(id);
    }

    // 현재 로그인한 계정의 ID 반환
    protected String getID() {
        if (account == null)
            return null;

        return account.getId();
    }

    // 현재 로그인한 계정이 플랫폼 자체 계정인지 확인
    public abstract boolean isPlatformAccount();

    // 로그인 여부 확인
    @Override
    public boolean isLogIn() {
        return account != null;
    }

    // 로그아웃
    @Override
    public boolean logOut() {

        if (!isLogIn())
            return false;

        account = null;

        printLog("Logout successful.");

        return true;
    }
}
