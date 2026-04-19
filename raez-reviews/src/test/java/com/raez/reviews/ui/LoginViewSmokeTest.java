package com.raez.reviews.ui;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

class LoginViewSmokeTest {
    @BeforeAll
    static void startJavaFxToolkit() throws Exception {
        JavaFxTestSupport.ensureStarted();
    }

    @Test
    void loginViewLoadsWithoutErrors() throws Exception {
        AtomicReference<Parent> rootReference = new AtomicReference<>();
        AtomicReference<Throwable> failureReference = new AtomicReference<>();
        CountDownLatch loadLatch = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(LoginViewSmokeTest.class.getResource("/fxml/reviews-login-view.fxml"));
                rootReference.set(loader.load());
            } catch (Throwable throwable) {
                failureReference.set(throwable);
            } finally {
                loadLatch.countDown();
            }
        });

        if (!loadLatch.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Login view did not load in time.");
        }

        Throwable failure = failureReference.get();
        if (failure != null) {
            throw new AssertionError("Login view failed to load.", failure);
        }

        assertNotNull(rootReference.get());
    }
}
