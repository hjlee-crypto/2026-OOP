package com.library.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.io.UncheckedIOException;

public final class MainController {
    private final ViewLoader loader;
    @FXML private StackPane content;
    @FXML private Button bookNav;
    @FXML private Button memberNav;
    @FXML private Button loanNav;
    @FXML private Button roomNav;

    public MainController(ViewLoader loader) {
        this.loader = loader;
    }

    @FXML private void initialize() { showBooks(); }
    @FXML private void showBooks() { show("book", bookNav); }
    @FXML private void showMembers() { show("member", memberNav); }
    @FXML private void showLoans() { show("loan", loanNav); }
    @FXML private void showRooms() { show("room", roomNav); }

    private void show(String name, Button selected) {
        try {
            content.getChildren().setAll(loader.load(name));
            for (Button button : new Button[]{bookNav, memberNav, loanNav, roomNav}) {
                button.getStyleClass().remove("selected");
            }
            selected.getStyleClass().add("selected");
        } catch (IOException e) {
            throw new UncheckedIOException("화면을 불러올 수 없습니다: " + name, e);
        }
    }
}
