package com.testforge.domain.execution;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class RunCaseStatusDistributionTest {

    @Test
    void returnsAllStatusesInStableOrderIncludingZeroCounts() {
        var summary = RunCaseStatusDistribution.summarize(List.of(
                RunCaseStatus.PASS,
                RunCaseStatus.FAIL,
                RunCaseStatus.PASS
        ));

        assertEquals(List.of(
                RunCaseStatus.NOT_RUN,
                RunCaseStatus.PASS,
                RunCaseStatus.FAIL,
                RunCaseStatus.BLOCKED
        ), summary.keySet().stream().toList());
        assertEquals(0, summary.get(RunCaseStatus.NOT_RUN));
        assertEquals(2, summary.get(RunCaseStatus.PASS));
        assertEquals(1, summary.get(RunCaseStatus.FAIL));
        assertEquals(0, summary.get(RunCaseStatus.BLOCKED));
    }
}
