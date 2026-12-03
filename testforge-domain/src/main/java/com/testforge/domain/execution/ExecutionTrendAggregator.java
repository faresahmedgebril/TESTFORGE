package com.testforge.domain.execution;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.TreeMap;

public final class ExecutionTrendAggregator {

    private ExecutionTrendAggregator() {
    }

    /**
     * Aggregates run-case states into chronological daily buckets.
     * The returned TreeMap keeps date ordering deterministic for reports.
     */
    public static NavigableMap<LocalDate, DailyRunMetrics> aggregate(
            Collection<RunCaseObservation> observations
    ) {
        Objects.requireNonNull(observations, "observations are required");

        Map<LocalDate, EnumMap<RunCaseStatus, Integer>> buckets = new TreeMap<>();
        for (RunCaseObservation observation : observations) {
            Objects.requireNonNull(observation, "observations cannot contain null");
            EnumMap<RunCaseStatus, Integer> counts = buckets.computeIfAbsent(
                    observation.date(),
                    ignored -> new EnumMap<>(RunCaseStatus.class)
            );
            counts.merge(observation.status(), 1, Integer::sum);
        }

        NavigableMap<LocalDate, DailyRunMetrics> result = new TreeMap<>();
        buckets.forEach((date, counts) -> result.put(date, new DailyRunMetrics(
                counts.getOrDefault(RunCaseStatus.NOT_RUN, 0),
                counts.getOrDefault(RunCaseStatus.PASS, 0),
                counts.getOrDefault(RunCaseStatus.FAIL, 0),
                counts.getOrDefault(RunCaseStatus.BLOCKED, 0)
        )));
        return Collections.unmodifiableNavigableMap(result);
    }
}
