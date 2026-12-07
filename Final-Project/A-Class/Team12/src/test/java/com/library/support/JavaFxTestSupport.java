package com.library.support;

import javafx.application.Platform;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/** 여러 UI 테스트 클래스가 한 JavaFX 런타임을 공유하고 전체 실행 종료 시 한 번만 닫는다. */
public final class JavaFxTestSupport implements BeforeAllCallback {
    @Override
    public void beforeAll(ExtensionContext context) {
        context.getRoot().getStore(ExtensionContext.Namespace.create(JavaFxTestSupport.class))
                .getOrComputeIfAbsent(Toolkit.class, ignored -> new Toolkit(), Toolkit.class);
    }

    private static final class Toolkit implements AutoCloseable {
        private Toolkit() {
            var ready = new CountDownLatch(1);
            Platform.startup(() -> {
                Platform.setImplicitExit(false);
                ready.countDown();
            });
            try {
                if (!ready.await(15, TimeUnit.SECONDS)) throw new IllegalStateException("JavaFX startup timed out");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("JavaFX startup interrupted", e);
            }
        }

        @Override public void close() { Platform.exit(); }
    }

    public static void onFxThread(FxAction action) throws Exception {
        var task = new FutureTask<Void>(() -> { action.run(); return null; });
        Platform.runLater(task);
        task.get(20, TimeUnit.SECONDS);
    }

    @FunctionalInterface
    public interface FxAction { void run() throws Exception; }
}
