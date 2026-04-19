package com.raez.reviews.ui;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;

final class JavaFxTestSupport {
    private static volatile boolean javafxStarted;

    private JavaFxTestSupport() {
    }

    static synchronized void ensureStarted() throws Exception {
        if (javafxStarted) {
            return;
        }

        CountDownLatch startupLatch = new CountDownLatch(1);
        try {
            Platform.startup(startupLatch::countDown);
        } catch (IllegalStateException exception) {
            if (!exception.getMessage().contains("already initialized")) {
                throw exception;
            }
            javafxStarted = true;
            return;
        }

        if (!startupLatch.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("JavaFX toolkit did not start in time.");
        }

        javafxStarted = true;
    }
}
