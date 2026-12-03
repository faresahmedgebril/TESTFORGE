package com.testforge.domain.execution;

import java.time.LocalDate;
import java.util.Objects;

public record RunCaseObservation(LocalDate date, RunCaseStatus status) {
    public RunCaseObservation {
        Objects.requireNonNull(date, "date is required");
        Objects.requireNonNull(status, "status is required");
    }
}
