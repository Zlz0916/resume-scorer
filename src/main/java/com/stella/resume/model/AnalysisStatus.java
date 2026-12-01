package com.stella.resume.model;

/**
 * 分析状态机。
 *
 * <pre>
 * PENDING ──开始分析──> ANALYZING ──成功──> SUCCESS
 *                            └──────失败──> FAILED
 * </pre>
 *
 * <p>为什么要显式建模状态？因为前端要轮询：
 * 只有 PENDING/ANALYZING 才需要继续等，SUCCESS/FAILED 才是终态。
 */
public enum AnalysisStatus {
    PENDING,
    ANALYZING,
    SUCCESS,
    FAILED;

    public boolean isFinished() {
        return this == SUCCESS || this == FAILED;
    }
}
