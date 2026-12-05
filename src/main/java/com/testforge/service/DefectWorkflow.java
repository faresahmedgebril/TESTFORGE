package com.testforge.service;
import java.util.Map;
import java.util.Set;

public final class DefectWorkflow {
    private static final Map<String,Set<String>> NEXT = Map.of(
        "NEW",Set.of("CONFIRMED","REJECTED"),
        "CONFIRMED",Set.of("IN_PROGRESS","REJECTED"),
        "IN_PROGRESS",Set.of("FIXED","REOPENED"),
        "FIXED",Set.of("RETEST","REOPENED"),
        "RETEST",Set.of("CLOSED","REOPENED"),
        "CLOSED",Set.of("REOPENED"),
        "REOPENED",Set.of("IN_PROGRESS","REJECTED"),
        "REJECTED",Set.of()
    );
    private DefectWorkflow() { }
    public static boolean canTransition(String current,String next) {
        return current != null && next != null && NEXT.getOrDefault(current,Set.of()).contains(next);
    }
    public static void requireTransition(String current,String next) {
        if (!canTransition(current,next))
            throw new IllegalArgumentException("Invalid defect transition: " + current + " → " + next);
    }
}
