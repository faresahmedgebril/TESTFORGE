package com.testforge.model;
public record TestCase(long testCaseId, long projectId, String caseKey, String title,
                       String priority, String status, String expectedResult) { }
