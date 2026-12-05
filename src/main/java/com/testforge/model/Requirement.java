package com.testforge.model;
public record Requirement(long requirementId, long projectId, String requirementKey,
                          String title, String description, String priority, String status) { }
