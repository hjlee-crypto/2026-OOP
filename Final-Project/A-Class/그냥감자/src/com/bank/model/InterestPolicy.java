package com.bank.model;

/**
 * [전략 패턴 + OCP] 이자 계산 규칙을 Account로부터 분리하는 인터페이스.
 *
 * 계좌 종류가 늘어나도 Account 코드는 바뀌지 않는다.
 * 이자 "지급 방식"(매회 지급 / 만기 1회 지급)도 정책이 스스로 선언한다.
 *
 * 파일 수를 줄이기 위해 기본 정책 3종은 이 인터페이스의 중첩 클래스로 모아 두었다.
 * (정책이 늘면 이 파일에 구현 하나를 추가하면 된다 - 기존 클래스 수정 없음)
 */
public interface InterestPolicy {

    /** 정책 이름(화면 표시용) */
    String getName();

    /** 연 이자율(%) - 표시용 */
    double getAnnualRate();

    /**
     * 주어진 잔액에 대해 이번 회차 이자를 계산한다.
     * @param balance 이자 계산 기준 잔액(원 단위)
     * @return 이자(원 단위, 소수점 버림)
     */
    long calculateInterest(long balance);

    /**
     * 이자를 평생 1회만 지급하는 정책인지 여부.
     * 기본은 매회 지급(false). 적금처럼 만기 일시 지급 상품만 true로 오버라이딩한다.
     */
    default boolean isPayableOnce() {
        return false;
    }

    /** 입출금: 연 0.10% 단리, 매회 지급 */
    class Checking implements InterestPolicy {

        private static final long RATE_BP = 10L; // 0.10% = 10 basis point

        @Override
        public String getName() { return "입출금 기본금리"; }

        @Override
        public double getAnnualRate() { return RATE_BP / 100.0; }

        @Override
        public long calculateInterest(long balance) {
            return balance * RATE_BP / 10000L;
        }
    }

    /** 예금: 연 3.50% 단리, 보관 개월 수에 비례, 매회 지급 */
    class Savings implements InterestPolicy {

        private static final long RATE_BP = 350L; // 3.50%
        private final int months;

        public Savings(int months) {
            this.months = months;
        }

        @Override
        public String getName() { return "예금 정기금리"; }

        @Override
        public double getAnnualRate() { return RATE_BP / 100.0; }

        @Override
        public long calculateInterest(long balance) {
            return balance * RATE_BP * months / (10000L * 12L);
        }
    }

    /**
     * 적금: 연 5.00% 단리, 만기 1회 지급.
     * 매월 납입금이 1개월씩만 예치된다고 보고 회차별 이자를 합산한다.
     * (n회 납입 시 가중치 합 = n(n+1)/2)
     */
    class Installment implements InterestPolicy {

        private static final long RATE_BP = 500L; // 5.00%
        private final long monthlyDeposit;
        private final int months;

        public Installment(long monthlyDeposit, int months) {
            this.monthlyDeposit = monthlyDeposit;
            this.months = months;
        }

        @Override
        public String getName() { return "적금 우대금리"; }

        @Override
        public double getAnnualRate() { return RATE_BP / 100.0; }

        @Override
        public long calculateInterest(long balance) {
            long weight = (long) months * (months + 1) / 2L;
            return monthlyDeposit * RATE_BP * weight / (10000L * 12L);
        }

        /** 적금 이자는 만기 1회 지급이 원칙 -> 중복 지급 금지 규칙을 정책이 선언한다. */
        @Override
        public boolean isPayableOnce() {
            return true;
        }
    }
}
