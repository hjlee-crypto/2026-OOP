package subway.exception;

/** 이미 사용한 쿠폰, 남의 쿠폰, 조건 미충족 쿠폰 사용 시도 등 */
public class CouponException extends SubwayException {

    public CouponException(String message) {
        super(message);
    }
}
