package com.testforge.model;

public record TestSuite(long suiteId, long projectId, String name, String description) {
    @Override public String toString() { return name; }
}