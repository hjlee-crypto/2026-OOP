// 경로: src/com/library/domain/Loanable.java
package com.library.domain;

/**
 * 대출 가능한 대상이 가져야 할 행위 정의
 */
// [OOP-추상화] 대출 대상의 핵심 행위만 정의
// [SOLID-ISP] 대출에 필요한 최소한의 메서드만 가진 작은 인터페이스
public interface Loanable {

    /** 대출 가능 여부 */
    boolean isAvailable();

    /** 대출 상태로 변경 */
    void markBorrowed();

    /** 반납(대출 가능) 상태로 변경 */
    void markReturned();
}
