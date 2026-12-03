package com.testforge.domain.execution;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.function.Function;

public final class RunQueueBuilder {

    private RunQueueBuilder() {
    }

    /**
     * Builds a FIFO queue while rejecting duplicate or null case identifiers.
     * The supplied collection order is preserved.
     */
    public static <T> ArrayDeque<T> build(
            Collection<T> testCases,
            Function<? super T, Long> idExtractor
    ) {
        Objects.requireNonNull(testCases, "testCases are required");
        Objects.requireNonNull(idExtractor, "idExtractor is required");

        var seenIds = new HashSet<Long>();
        var queue = new ArrayDeque<T>();

        for (T testCase : testCases) {
            Objects.requireNonNull(testCase, "testCases cannot contain null");
            Long id = Objects.requireNonNull(idExtractor.apply(testCase), "test case ID cannot be null");
            if (id <= 0) {
                throw new IllegalArgumentException("test case ID must be positive");
            }
            if (!seenIds.add(id)) {
                throw new IllegalArgumentException("Duplicate test case ID: " + id);
            }
            queue.addLast(testCase);
        }

        return queue;
    }
}
