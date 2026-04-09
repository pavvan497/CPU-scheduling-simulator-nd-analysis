package org.example.model;

import java.util.List;
import java.util.Map;

public class SimulationStep {
    public String currentCpu;
    public List<String> readyQueue;
    public Map<String, Integer> remainingBurst;
    public Map<String, Integer> waitingTime;
    public Map<String, Integer> progress;
    public int time;

    public SimulationStep(String currentCpu, List<String> readyQueue,
                          Map<String, Integer> remainingBurst,
                          Map<String, Integer> waitingTime,
                          Map<String, Integer> progress,
                          int time) {
        this.currentCpu = currentCpu;
        this.readyQueue = readyQueue;
        this.remainingBurst = remainingBurst;
        this.waitingTime = waitingTime;
        this.progress = progress;
        this.time = time;
    }
}