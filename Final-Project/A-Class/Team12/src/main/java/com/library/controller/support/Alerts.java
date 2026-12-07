package com.library.controller.support;

import javafx.scene.control.Alert;
import javafx.stage.Window;

/** Controller 전용. JavaFX Application Thread에서 호출한다. Service에서는 사용하지 않는다. */
public final class Alerts {
    private Alerts() { }

    public static void showInformation(Window owner, String message) {
        show(owner, Alert.AlertType.INFORMATION, "안내", message);
    }

    public static void showError(Window owner, String message) {
        show(owner, Alert.AlertType.ERROR, "입력 및 처리 오류", message);
    }

    private static void show(Window owner, Alert.AlertType type, String title, String message) {
        var alert = new Alert(type);
        if (owner != null) alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
