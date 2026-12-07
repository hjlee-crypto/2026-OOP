package com.library.service;

import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.Repository;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * 팀원 B 담당.
 * 모든 조회 결과는 저장소 스냅샷이며 별도 회원 목록을 유지하지 않는다.
 */
public final class MemberService {

    private final Repository<Member, String> members;
    private final Repository<Loan, String> loans;

    public MemberService(Repository<Member, String> members,
                         Repository<Loan, String> loans) {
        this.members = Objects.requireNonNull(members, "members");
        this.loans = Objects.requireNonNull(loans, "loans");
    }

    // 전체 회원 조회
    public List<Member> getAllMembers() {
        return members.findAll();
    }

    // 회원 ID로 회원 조회. 경계 공백만 제거하고 대소문자·내부 공백은 보존한다.
    public Optional<Member> findById(String memberId) {
        return members.findById(Objects.requireNonNull(memberId, "memberId").strip());
    }

    /**
     * 회원 등록
     * 이미 등록된 회원 ID는 허용하지 않는다.
     */
    public void registerMember(Member member) {

        Objects.requireNonNull(member, "member");

        if (members.findById(member.getMemberId()).isPresent()) {
            throw new IllegalStateException(
                    "이미 등록된 회원 ID입니다: " + member.getMemberId()
            );
        }

        members.save(member);
    }

    /**
     * 회원 정보 수정
     * 기존 회원의 ID, 등록일, 유형은 유지한다.
     */
    public void updateMember(
            String memberId,
            String name,
            String phone
    ) {
        String normalizedId = Objects.requireNonNull(memberId, "memberId").strip();
        Member existingMember = members.findById(normalizedId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 회원입니다: " + normalizedId
                        )
                );

        Member updatedMember =
                existingMember.withUpdatedInfo(name, phone);

        members.save(updatedMember);
    }

    /**
     * 이름 또는 회원 ID로 회원 검색
     * 대소문자를 구분하지 않으며 부분 일치를 지원한다.
     * 검색어가 비어 있으면 전체 회원을 반환한다.
     */
    public List<Member> searchMembers(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return members.findAll();
        }

        String searchKeyword = keyword.strip().toLowerCase(Locale.ROOT);

        return members.findAll().stream()
                .filter(member ->
                        member.getName().toLowerCase(Locale.ROOT)
                                .contains(searchKeyword)
                                ||
                                member.getMemberId().toLowerCase(Locale.ROOT)
                                        .contains(searchKeyword)
                )
                .toList();
    }

    /**
     * 회원별 전체 대출 이력 조회
     * 반납 여부와 관계없이 해당 회원의 모든 대출 기록을 반환한다.
     */
    public List<Loan> getLoanHistory(String memberId) {

        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException(
                    "회원 ID를 입력해야 합니다."
            );
        }

        String normalizedId = memberId.strip();

        if (members.findById(normalizedId).isEmpty()) {
            throw new IllegalArgumentException(
                    "존재하지 않는 회원입니다: " + normalizedId
            );
        }

        return loans.findAll().stream()
                .filter(loan -> loan.getMemberId().equals(normalizedId))
                .toList();
    }
}
