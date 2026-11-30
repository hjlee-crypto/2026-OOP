// 경로: src/com/library/exception/MemberNotFoundException.java
package com.library.exception;

/**
 * 존재하지 않는 회원 조회 시 발생
 */
// [OOP-상속]
public class MemberNotFoundException extends LibraryException {

    public MemberNotFoundException(Long memberId) {
        super("회원을 찾을 수 없습니다. (회원 ID: " + memberId + ")");
    }
}
