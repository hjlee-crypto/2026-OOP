package com.library.controller;

import com.library.ApplicationContext;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.util.Objects;

/** FXML에 선언된 Controller를 생성자 주입으로 생성하는 공통 로더. */
public final class ViewLoader {
    private final ApplicationContext context;

    public ViewLoader(ApplicationContext context) {
        this.context = Objects.requireNonNull(context, "context");
    }

    public Parent load(String name) throws IOException {
        var url = Objects.requireNonNull(getClass().getResource("/fxml/" + name + ".fxml"),
                "FXML resource: " + name);
        var loader = new FXMLLoader(url);
        loader.setControllerFactory(this::createController);
        return loader.load();
    }

    private Object createController(Class<?> type) {
        if (type == MainController.class) return new MainController(this);
        if (type == BookController.class) return new BookController(context.getBookService());
        if (type == MemberController.class) return new MemberController(context.getMemberService());
        if (type == LoanController.class) return new LoanController(context.getLoanService());
        if (type == RoomReservationController.class) return new RoomReservationController(context.getRoomReservationService());
        throw new IllegalArgumentException("Unknown controller: " + type.getName());
    }
}
