package com.testforge.domain.defect;

import java.time.Instant;
import java.util.Objects;

public record DefectSummary(
        long defectId,
        DefectSeverity severity,
        DefectPriority priority,
        Instant createdAt
) {
    public DefectSummary {
        if (defectId <= 0) {
            throw new IllegalArgumentException("defectId must be positive");
        }
        Objects.requireNonNull(severity, "severity is required");
        Objects.requireNonNull(priority, "priority is required");
        Objects.requireNonNull(createdAt, "createdAt is required");
    }
}
