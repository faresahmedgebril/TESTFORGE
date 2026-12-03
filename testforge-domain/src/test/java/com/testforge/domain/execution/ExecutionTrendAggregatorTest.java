package com.testforge.domain.execution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class ExecutionTrendAggregatorTest {

    @Test
    void aggregatesOutcomesAndReturnsChronologicalDates() {
        var early = LocalDate.parse("2026-11-30");
        var late = LocalDate.parse("2026-12-02");

        var result = ExecutionTrendAggregator.aggregate(List.of(
                new RunCaseObservation(late, RunCaseStatus.FAIL),
                new RunCaseObservation(early, RunCaseStatus.PASS),
                new RunCaseObservation(late, RunCaseStatus.BLOCKED),
                new RunCaseObservation(late, RunCaseStatus.NOT_RUN)
        ));

        assertEquals(List.of(early, late), result.keySet().stream().toList());
        assertEquals(1, result.get(early).passed());
        assertEquals(1, result.get(late).failed());
        assertEquals(1, result.get(late).blocked());
        assertEquals(1, result.get(late).notRun());
        assertEquals(3, result.get(late).total());
    }

    @Test
    void rejectsNullObservationCollection() {
        assertThrows(NullPointerException.class,
                () -> ExecutionTrendAggregator.aggregate(null));
    }
}
