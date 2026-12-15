package com.testforge.model;

public record TestSuite(long suiteId, long projectId, String name,
                        String description, long testCaseCount) {
    @Override
    public String toString() {
        return name;
    }
}
