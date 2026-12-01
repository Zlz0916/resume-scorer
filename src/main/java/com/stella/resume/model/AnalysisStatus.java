package com.stella.resume.model;

/** 分析状态机。 */
public enum AnalysisStatus {
    PENDING,
    ANALYZING,
    SUCCESS,
    FAILED;

    public boolean isFinished() {
        return this == SUCCESS || this == FAILED;
    }
}
