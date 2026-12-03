package com.testforge.domain.execution;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class RunCaseStatusDistribution {

    private RunCaseStatusDistribution() {
    }

    /**
     * Returns a stable display order: Not Run, Pass, Fail, Blocked.
     * Missing states are returned with a zero count.
     */
    public static Map<RunCaseStatus, Integer> summarize(Collection<RunCaseStatus> statuses) {
        Objects.requireNonNull(statuses, "statuses are required");

        Map<RunCaseStatus, Integer> counts = new LinkedHashMap<>();
        for (RunCaseStatus status : RunCaseStatus.values()) {
            counts.put(status, 0);
        }
        for (RunCaseStatus status : statuses) {
            Objects.requireNonNull(status, "statuses cannot contain null");
            counts.compute(status, (ignored, count) -> count + 1);
        }
        return Collections.unmodifiableMap(counts);
    }
}
