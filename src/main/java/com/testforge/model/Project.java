package com.testforge.model;
public record Project(long projectId, String projectKey, String name, String description, String status) {
    @Override public String toString() { return projectKey + " — " + name; }
}
