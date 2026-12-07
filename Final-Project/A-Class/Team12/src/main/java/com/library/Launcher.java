package com.library;

import javafx.application.Application;

/** Application을 상속하지 않는 진입점. IDE/classpath 실행 시에도 명시적으로 JavaFX를 시작한다. */
public final class Launcher {
    private Launcher() { }

    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
