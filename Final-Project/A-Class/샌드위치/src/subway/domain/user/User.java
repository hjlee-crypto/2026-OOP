package subway.domain.user;

import java.io.Serializable;

/**
 * 고객과 매장 직원의 공통 부모 (추상성 + 상속).
 * 도메인 클래스이므로 화면(UI)을 알지 못한다.
 * 사용자 종류에 따라 다른 처리가 필요하면 accept()로 UserVisitor에게 자기 종류를 알려준다 (다형성).
 */
public abstract class User implements Serializable {

    private final String id;
    private final String name;

    protected User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public abstract String getRoleLabel();

    /** 자기 종류에 맞는 visitor 메소드를 호출한다 (if/instanceof 없이 종류별 처리) */
    public abstract <R> R accept(UserVisitor<R> visitor);

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
