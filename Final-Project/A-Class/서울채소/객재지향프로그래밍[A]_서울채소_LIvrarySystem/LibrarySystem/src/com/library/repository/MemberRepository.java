// 경로: src/com/library/repository/MemberRepository.java
package com.library.repository;

import com.library.domain.Member;

/**
 * 회원 저장소
 */
// [OOP-상속] 제네릭 메모리 저장소를 상속해 ID 추출 방식만 지정
public class MemberRepository extends InMemoryRepository<Member, Long> {

    public MemberRepository() {
        super(Member::getId);
    }
}
