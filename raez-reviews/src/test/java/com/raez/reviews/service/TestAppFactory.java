package com.raez.reviews.service;

import java.nio.file.Path;

import com.raez.reviews.app.AppContext;

final class TestAppFactory {
    private TestAppFactory() {
    }

    static AppContext create(Path tempDirectory) {
        return new AppContext(tempDirectory.resolve("reviews-test.db"));
    }
}
