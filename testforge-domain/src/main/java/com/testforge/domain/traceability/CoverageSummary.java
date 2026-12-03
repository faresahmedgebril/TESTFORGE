package com.testforge.domain.traceability;

public record CoverageSummary(
        int totalRequirements,
        int coveredRequirements,
        int uncoveredRequirements,
        double coveragePercent
) {
    public CoverageSummary {
        if (totalRequirements < 0 || coveredRequirements < 0 || uncoveredRequirements < 0) {
            throw new IllegalArgumentException("Coverage counts cannot be negative");
        }
        if (coveredRequirements + uncoveredRequirements != totalRequirements) {
            throw new IllegalArgumentException("Covered and uncovered counts must equal total");
        }
        if (!Double.isFinite(coveragePercent) || coveragePercent < 0.0 || coveragePercent > 100.0) {
            throw new IllegalArgumentException("Coverage percentage must be between 0 and 100");
        }
    }
}
