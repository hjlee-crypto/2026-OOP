package com.bank.exception;

import java.util.List;

/**
 * 등록되지 않은 계좌 종류 코드를 요청한 경우.
 * 사용 가능한 코드 목록을 은행(Bank)에서 받아 메시지에 담는다(종류가 늘어도 메시지가 자동으로 맞는다).
 */
public class UnsupportedAccountTypeException extends BankException {

    private final String typeCode;

    public UnsupportedAccountTypeException(String typeCode, List<String> availableCodes) {
        super(String.format("계좌 종류는 %s 중에서 선택하세요. (입력값: %s)",
                String.join(", ", availableCodes), typeCode));
        this.typeCode = typeCode;
    }

    public String getTypeCode() { return typeCode; }
}
