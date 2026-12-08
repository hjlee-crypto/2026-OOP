
package Controllers.DataManager;

import Entities.Account.Account;

public class AccountDataManager<T extends Account>
        extends CommonDataManager<T> {

    // ID를 이용한 계정 조회
    public T getAccount(String userId) {
        for (T account : data) {
            if (account.getId().equals(userId))
                return account;
        }

        return null;
    }

    // 계정 등록
    public boolean addAccount(T account) {
        if (account == null || getAccount(account.getId()) != null)
            return false;

        return addData(account);
    }

    // 계정 삭제
    public boolean removeAccount(String userId) {
        T account = getAccount(userId);

        if (account == null)
            return false;

        return removeData(account);
    }

    // 계정 존재 여부
    public boolean containsAccount(String userId) {
        return getAccount(userId) != null;
    }

    // 계정 종류별 조회
    public java.util.List<T> getAccountsByType(String type) {
        return getData(account ->
                account.getAccountType().equalsIgnoreCase(type));
    }

    // 닉네임으로 계정 검색
    public java.util.List<T> getAccountsByNickname(String nickname) {
        return getData(account ->
                account.getNickname().toLowerCase()
                        .contains(nickname.toLowerCase()));
    }
}
