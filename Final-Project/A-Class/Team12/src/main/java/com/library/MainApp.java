package com.library;

import com.library.config.DevelopmentData;
import com.library.controller.ViewLoader;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Objects;

/** JavaFX 창과 Scene 구성. 실행 진입점은 Launcher이며 이 클래스에는 main을 두지 않는다. */
public final class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        var parameters = getParameters();
        boolean development = parameters != null && parameters.getRaw().contains("--dev");
        var context = development ? DevelopmentData.createContext(LocalDate.now()) : new ApplicationContext();
        var loader = new ViewLoader(context);
        var scene = new Scene(loader.load("main"), 1180, 800);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/css/style.css"), "style.css").toExternalForm());
        stage.setTitle("도서관 통합 관리 시스템" + (development ? " [개발 샘플]" : ""));
        stage.setMinWidth(1000);
        stage.setMinHeight(740);
        stage.setScene(scene);
        stage.show();
    }
}
