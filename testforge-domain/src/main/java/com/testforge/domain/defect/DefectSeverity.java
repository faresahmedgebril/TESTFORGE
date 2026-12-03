package com.testforge.domain.defect;

public enum DefectSeverity {
    CRITICAL(0),
    HIGH(1),
    MEDIUM(2),
    LOW(3);

    private final int rank;

    DefectSeverity(int rank) {
        this.rank = rank;
    }

    public int rank() {
        return rank;
    }
}
