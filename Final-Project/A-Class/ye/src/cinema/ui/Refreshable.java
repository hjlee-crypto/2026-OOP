package cinema.ui;

/**
 * 탭을 열 때마다 최신 데이터로 화면을 다시 그리기 위한 규약.
 * MainFrame은 각 탭이 어떤 화면인지 몰라도 refresh()만 호출하면 된다. (다형성)
 */
public interface Refreshable {

    void refresh();
}
