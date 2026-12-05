package com.testforge.model;
public record ProjectSummary(long total, long passed, long failed, long blocked,
                             long notRun, long openDefects, double passRate) { }
