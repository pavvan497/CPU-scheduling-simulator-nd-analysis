package org.example.model;

public class PerformanceMetrics {
    public double avgWaitingTime;
    public double avgTurnaroundTime;
    public int totalExecutionTime;

    public PerformanceMetrics(double avgWaitingTime, double avgTurnaroundTime, int totalExecutionTime) {
        this.avgWaitingTime = avgWaitingTime;
        this.avgTurnaroundTime = avgTurnaroundTime;
        this.totalExecutionTime = totalExecutionTime;
    }
}