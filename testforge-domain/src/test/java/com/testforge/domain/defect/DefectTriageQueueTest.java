package com.testforge.domain.defect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class DefectTriageQueueTest {

    @Test
    void retrievesHighestRiskDefectFirst() {
        var queue = new DefectTriageQueue();
        queue.offer(new DefectSummary(10, DefectSeverity.LOW, DefectPriority.HIGHEST,
                Instant.parse("2026-01-01T10:00:00Z")));
        queue.offer(new DefectSummary(20, DefectSeverity.CRITICAL, DefectPriority.HIGH,
                Instant.parse("2026-01-02T10:00:00Z")));
        queue.offer(new DefectSummary(30, DefectSeverity.CRITICAL, DefectPriority.HIGHEST,
                Instant.parse("2026-01-03T10:00:00Z")));

        assertEquals(30L, queue.peek().defectId());
        assertEquals(30L, queue.poll().defectId());
        assertEquals(20L, queue.poll().defectId());
        assertEquals(10L, queue.poll().defectId());
        assertTrue(queue.isEmpty());
    }
}
