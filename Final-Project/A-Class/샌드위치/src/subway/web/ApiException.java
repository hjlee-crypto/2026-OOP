package subway.web;

/** 웹 요청 처리 중 HTTP 상태 코드와 함께 돌려줄 오류 (401 로그인 필요, 403 권한 없음, 404 없음 등) */
public class ApiException extends RuntimeException {

    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
