package com.testforge.domain.traceability;

public record TraceabilityLink(long requirementId, long testCaseId) {
    public TraceabilityLink {
        if (requirementId <= 0 || testCaseId <= 0) {
            throw new IllegalArgumentException("Traceability identifiers must be positive");
        }
    }
}
