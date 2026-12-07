package subway.domain.user;

/**
 * 사용자 종류에 따라 다른 일을 해야 하는 쪽(예: 화면 선택)이 구현하는 인터페이스 (Visitor 패턴).
 * 도메인은 이 인터페이스만 알고, 실제로 무엇을 할지는 바깥(UI 등)이 정한다.
 * 새 사용자 종류를 추가하면 여기에 메소드가 하나 늘어나고,
 * 구현 클래스가 그 메소드를 만들지 않으면 컴파일 오류가 나서 빠뜨릴 수 없다.
 */
public interface UserVisitor<R> {

    /** 회원과 비회원(Guest) 모두 고객으로 방문한다 */
    R visitCustomer(Customer customer);

    R visitStoreStaff(StoreStaff staff);
}
