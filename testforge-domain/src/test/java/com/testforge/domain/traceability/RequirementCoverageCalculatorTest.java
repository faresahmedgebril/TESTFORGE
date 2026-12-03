package com.testforge.domain.traceability;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

class RequirementCoverageCalculatorTest {

    @Test
    void countsRequirementAsCoveredOnlyWhenItHasAnActiveLinkedCase() {
        var links = Map.of(
                1L, Set.of(10L, 11L),
                2L, Set.of(12L),
                3L, Set.of(13L)
        );

        var result = RequirementCoverageCalculator.calculate(
                List.of(1L, 2L, 3L, 4L),
                links,
                Set.of(10L, 13L)
        );

        assertEquals(4, result.totalRequirements());
        assertEquals(2, result.coveredRequirements());
        assertEquals(2, result.uncoveredRequirements());
        assertEquals(50.0, result.coveragePercent());
    }

    @Test
    void returnsZeroPercentWhenThereAreNoRequirements() {
        var result = RequirementCoverageCalculator.calculate(
                List.of(),
                Map.of(),
                Set.of()
        );

        assertEquals(0, result.totalRequirements());
        assertEquals(0, result.coveredRequirements());
        assertEquals(0, result.uncoveredRequirements());
        assertEquals(0.0, result.coveragePercent());
    }

    @Test
    void doesNotCountDuplicateRequirementIdsMoreThanOnce() {
        var result = RequirementCoverageCalculator.calculate(
                List.of(1L, 1L, 2L),
                Map.of(1L, Set.of(10L)),
                Set.of(10L)
        );

        assertEquals(2, result.totalRequirements());
        assertEquals(1, result.coveredRequirements());
        assertEquals(1, result.uncoveredRequirements());
        assertEquals(50.0, result.coveragePercent());
    }
}
