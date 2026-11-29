// 경로: src/com/library/service/MemberService.java
package com.library.service;

import com.library.domain.Member;
import com.library.domain.MemberGrade;
import com.library.exception.BookInUseException;
import com.library.exception.MemberNotFoundException;
import com.library.repository.LoanQueryRepository;
import com.library.repository.Repository;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 회원 관리 서비스 (등록·삭제·조회)
 */
// [SOLID-SRP] 회원 관련 비즈니스 로직만 담당
public class MemberService {

    // [SOLID-DIP] 인터페이스 타입으로 선언, 생성자 주입
    // (12주차 개선: 대출 저장소를 LoanQueryRepository로 받아 대출 조회 로직 중복 제거)
    private final Repository<Member, Long> memberRepository;
    private final LoanQueryRepository loanRepository;
    private final AtomicLong sequence;

    public MemberService(Repository<Member, Long> memberRepository, LoanQueryRepository loanRepository) {
        this.memberRepository = Objects.requireNonNull(memberRepository);
        this.loanRepository = Objects.requireNonNull(loanRepository);
        long maxId = memberRepository.findAll().stream().mapToLong(Member::getId).max().orElse(0);
        this.sequence = new AtomicLong(maxId);
    }

    /** 회원 등록 - 등급이 알맞은 하위 클래스를 생성 */
    // [SOLID-OCP] 등급별 분기(switch) 없음 → 새 등급이 추가돼도 이 메서드는 수정하지 않음
    // [OOP-다형성] 실제 타입(Regular/Premium)을 몰라도 Member로 다룸
    public Member register(String name, String phone, MemberGrade grade) {
        Objects.requireNonNull(grade, "회원 등급은 필수입니다.");
        Member member = grade.create(sequence.incrementAndGet(), name, phone);
        return memberRepository.save(member);
    }

    /** 회원 삭제 - 대출 중인 도서가 있으면 예외 */
    public void delete(Long memberId) {
        Member member = findById(memberId);
        int activeLoans = loanRepository.findActiveLoansByMemberId(memberId).size();
        if (member.getCurrentLoanCount() > 0 || activeLoans > 0) {
            throw BookInUseException.forMember(member.getId(), member.getName(),
                    Math.max(activeLoans, member.getCurrentLoanCount()));
        }
        memberRepository.delete(memberId);
    }

    /** 전체 회원 조회 */
    public List<Member> findAll() {
        return memberRepository.findAll();
    }

    /** ID로 회원 조회 - 없으면 예외 */
    public Member findById(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }
}
