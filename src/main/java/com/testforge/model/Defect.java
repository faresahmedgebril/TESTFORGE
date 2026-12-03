package com.testforge.model;
public record Defect(long defectId, long projectId, String defectKey, String title,
                     String severity, String priority, String status, String actualResult) { }
