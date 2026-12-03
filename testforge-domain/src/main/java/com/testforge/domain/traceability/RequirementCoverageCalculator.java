package com.testforge.domain.traceability;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class RequirementCoverageCalculator {

    private RequirementCoverageCalculator() {
    }

    /**
     * Calculates design coverage: a requirement is covered when it has at least
     * one linked active test case. This is not the same as test execution pass rate.
     */
    public static CoverageSummary calculate(
            Collection<Long> requirementIds,
            Map<Long, Set<Long>> requirementToTestCaseIds,
            Set<Long> activeTestCaseIds
    ) {
        Objects.requireNonNull(requirementIds, "requirementIds are required");
        Objects.requireNonNull(requirementToTestCaseIds, "requirementToTestCaseIds are required");
        Objects.requireNonNull(activeTestCaseIds, "activeTestCaseIds are required");

        Set<Long> uniqueRequirements = new HashSet<>(requirementIds);
        if (uniqueRequirements.contains(null)) {
            throw new IllegalArgumentException("Requirement IDs cannot contain null");
        }

        int covered = 0;
        for (Long requirementId : uniqueRequirements) {
            Set<Long> linkedCases = requirementToTestCaseIds.getOrDefault(requirementId, Set.of());
            boolean hasActiveCase = linkedCases.stream()
                    .filter(Objects::nonNull)
                    .anyMatch(activeTestCaseIds::contains);
            if (hasActiveCase) {
                covered++;
            }
        }

        int total = uniqueRequirements.size();
        int uncovered = total - covered;
        double percentage = total == 0 ? 0.0 : (covered * 100.0) / total;

        return new CoverageSummary(total, covered, uncovered, percentage);
    }
}
