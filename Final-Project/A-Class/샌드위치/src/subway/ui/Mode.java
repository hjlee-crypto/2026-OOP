package subway.ui;

/** 로그인 후 실행되는 화면 묶음. 고객 모드와 매장 모드가 구현한다. */
public interface Mode {

    /** 로그아웃할 때까지 화면을 실행한다 */
    void run();
}
