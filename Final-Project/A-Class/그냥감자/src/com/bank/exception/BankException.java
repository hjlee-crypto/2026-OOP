package com.bank.exception;

/**
 * [예외 계층의 최상위] 은행 업무 중 발생하는 모든 "예상 가능한" 오류의 공통 부모.
 *
 * 왜 필요한가:
 *  - IllegalArgumentException 하나로 "숫자 아님 / 음수 금액 / 없는 계좌"를 모두 표현하면
 *    호출부는 무엇이 잘못됐는지 구분할 수 없다.
 *  - 화면(Main)은 BankException 하나만 잡으면 사용자 안내가 필요한 모든 상황을 처리한다.
 *    (검증 실패 = 사용자 입력 문제, 그 외 RuntimeException = 진짜 버그)
 *
 * 하위 예외 5종:
 *  - InsufficientBalanceException  잔액 부족
 *  - AccountNotFoundException      없는 계좌번호
 *  - InvalidAmountException        0원 이하 금액
 *  - InvalidInputException         형식 오류(숫자 아님/빈 값/1 미만 개월 수)
 *  - UnsupportedAccountTypeException 없는 계좌 종류 코드
 */
public class BankException extends RuntimeException {

    public BankException(String message) {
        super(message);
    }

    public BankException(String message, Throwable cause) {
        super(message, cause);
    }
}
