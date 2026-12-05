package com.testforge.model;
public record RunCase(long runCaseId, long testRunId, long testCaseId, String caseKey,
                      String title, String result, String actualResult) { }
