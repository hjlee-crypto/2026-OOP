package subway.domain.user;

/** 매장 직원. 주문 상태를 제조 중·완료로 바꿀 수 있는 유일한 사용자 */
public class StoreStaff extends User {

    public StoreStaff(String id, String name) {
        super(id, name);
    }

    @Override
    public String getRoleLabel() {
        return "매장";
    }

    @Override
    public <R> R accept(UserVisitor<R> visitor) {
        return visitor.visitStoreStaff(this);
    }
}
