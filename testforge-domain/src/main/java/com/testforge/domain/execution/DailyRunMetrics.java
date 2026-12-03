package com.testforge.domain.execution;

public record DailyRunMetrics(
        int notRun,
        int passed,
        int failed,
        int blocked
) {
    public int total() {
        return notRun + passed + failed + blocked;
    }
}
