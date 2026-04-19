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

class DashboardViewSmokeTest {
    @BeforeAll
    static void startJavaFxToolkit() throws Exception {
        JavaFxTestSupport.ensureStarted();
    }

    @Test
    void customerDashboardLoadsWithoutErrors() throws Exception {
        assertLoads("/fxml/reviews-customer-dashboard.fxml");
    }

    @Test
    void adminDashboardLoadsWithoutErrors() throws Exception {
        assertLoads("/fxml/reviews-admin-dashboard.fxml");
    }

    private void assertLoads(String resourcePath) throws Exception {
        AtomicReference<Parent> rootReference = new AtomicReference<>();
        AtomicReference<Throwable> failureReference = new AtomicReference<>();
        CountDownLatch loadLatch = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(DashboardViewSmokeTest.class.getResource(resourcePath));
                rootReference.set(loader.load());
            } catch (Throwable throwable) {
                failureReference.set(throwable);
            } finally {
                loadLatch.countDown();
            }
        });

        if (!loadLatch.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("View did not load in time: " + resourcePath);
        }

        Throwable failure = failureReference.get();
        if (failure != null) {
            throw new AssertionError("View failed to load: " + resourcePath, failure);
        }

        assertNotNull(rootReference.get());
    }
}
