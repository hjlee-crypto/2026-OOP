package subway.ui;

/**
 * 고객 모드의 메뉴 항목 하나(화면 하나).
 * CustomerMode는 화면 목록을 돌면서 제목을 보여주고, 고른 화면의 show()만 호출한다 (다형성).
 * 새 메뉴를 추가하려면 이 인터페이스를 구현한 클래스를 만들어 목록에 넣으면 된다 (개방-폐쇄).
 */
interface Screen {

    /** 메뉴에 표시할 이름 */
    String title();

    void show();
}
