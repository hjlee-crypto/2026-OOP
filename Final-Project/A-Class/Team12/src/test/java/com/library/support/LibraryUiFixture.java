package com.library.support;

import com.library.ApplicationContext;
import com.library.controller.ViewLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/** FX 스레드에서 실제 앱 화면을 열고 테스트 종료 시 창을 닫는다. */
public final class LibraryUiFixture implements AutoCloseable {
    public final ApplicationContext context;
    private final Parent root;
    private final Stage stage = new Stage();

    public LibraryUiFixture(ApplicationContext context) throws Exception {
        this.context = context;
        root = new ViewLoader(context).load("main");
        stage.setScene(new Scene(root, 1180, 800));
        stage.show();
        root.applyCss();
        root.layout();
    }

    public Node node(String id) {
        Node found = root.lookup("#" + id);
        assertNotNull(found, id);
        return found;
    }
    public void press(String id) { ((Button) node(id)).fire(); root.applyCss(); root.layout(); }
    public void text(String id, String value) { ((TextField) node(id)).setText(value); }
    public String status() { return ((Label) node("statusLabel")).getText(); }
    @SuppressWarnings("unchecked") public <T> TableView<T> table(String id) { return (TableView<T>) node(id); }
    @Override public void close() { stage.close(); }
}
