package com.testforge.domain.defect;

public enum DefectPriority {
    HIGHEST(0),
    HIGH(1),
    MEDIUM(2),
    LOW(3),
    LOWEST(4);

    private final int rank;

    DefectPriority(int rank) {
        this.rank = rank;
    }

    public int rank() {
        return rank;
    }
}
