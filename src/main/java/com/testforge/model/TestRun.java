package com.testforge.model;
public record TestRun(long testRunId, long projectId, String runCode, String name,
                      String environment, String buildVersion, String status) { }
