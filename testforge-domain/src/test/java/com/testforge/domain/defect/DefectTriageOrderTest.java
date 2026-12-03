package com.testforge.domain.defect;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

class DefectTriageOrderTest {

    @Test
    void sortsBySeverityThenPriorityThenAgeThenId() {
        Instant older = Instant.parse("2026-01-01T10:00:00Z");
        Instant newer = Instant.parse("2026-01-02T10:00:00Z");

        var low = new DefectSummary(1, DefectSeverity.LOW, DefectPriority.HIGHEST, older);
        var highPriority = new DefectSummary(2, DefectSeverity.HIGH, DefectPriority.LOW, older);
        var highCriticalPriority = new DefectSummary(3, DefectSeverity.HIGH, DefectPriority.HIGHEST, newer);
        var samePriorityOlder = new DefectSummary(4, DefectSeverity.CRITICAL, DefectPriority.HIGH, older);
        var samePriorityNewer = new DefectSummary(5, DefectSeverity.CRITICAL, DefectPriority.HIGH, newer);

        var ordered = List.of(low, highPriority, highCriticalPriority, samePriorityNewer, samePriorityOlder)
                .stream()
                .sorted(DefectTriageOrder.COMPARATOR)
                .toList();

        assertEquals(List.of(4L, 5L, 3L, 2L, 1L),
                ordered.stream().map(DefectSummary::defectId).toList());
    }
}
