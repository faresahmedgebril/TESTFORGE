package com.testforge.domain.defect;

import java.util.Comparator;

public final class DefectTriageOrder {

    private DefectTriageOrder() {
    }

    /**
     * Orders defects by severity, then priority, then oldest creation time,
     * then ID to guarantee deterministic ordering for ties.
     */
    public static final Comparator<DefectSummary> COMPARATOR =
            Comparator.comparingInt((DefectSummary defect) -> defect.severity().rank())
                    .thenComparingInt(defect -> defect.priority().rank())
                    .thenComparing(DefectSummary::createdAt)
                    .thenComparingLong(DefectSummary::defectId);
}
