package org.example.algorithms;

import org.example.model.PerformanceMetrics;
import org.example.model.Process;
import org.example.model.SimulationStep;

import java.util.*;

public class PriorityScheduling {

    public static List<SimulationStep> getSimulationSteps(List<Process> processes) {
        List<SimulationStep> steps = new ArrayList<>();

        List<Process> list = new ArrayList<>();
        for (Process p : processes) {
            list.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
        }

        int n = list.size();

        Map<String, Integer> remaining = new LinkedHashMap<>();
        Map<String, Integer> waiting = new LinkedHashMap<>();
        Map<String, Integer> progress = new LinkedHashMap<>();

        for (Process p : list) {
            String name = "P" + p.pid;
            remaining.put(name, p.burstTime);
            waiting.put(name, 0);
            progress.put(name, 0);
        }

        int completed = 0;
        int currentTime = 0;

        while (completed < n) {
            Process current = null;

            for (Process p : list) {
                String name = "P" + p.pid;
                if (p.arrivalTime <= currentTime && remaining.get(name) > 0) {
                    if (current == null || p.priority < current.priority) {
                        current = p;
                    } else if (p.priority == current.priority) {
                        if (p.arrivalTime < current.arrivalTime) {
                            current = p;
                        }
                    }
                }
            }

            if (current == null) {
                currentTime++;
                continue;
            }

            String currentName = "P" + current.pid;

            remaining.put(currentName, remaining.get(currentName) - 1);

            int done = current.burstTime - remaining.get(currentName);
            int percent = (int) (((double) done / current.burstTime) * 100);
            progress.put(currentName, percent);

            List<String> readyQueue = new ArrayList<>();

            for (Process p : list) {
                String name = "P" + p.pid;
                if (!name.equals(currentName) && p.arrivalTime <= currentTime && remaining.get(name) > 0) {
                    readyQueue.add(name);
                    waiting.put(name, waiting.get(name) + 1);
                }
            }

            steps.add(new SimulationStep(
                    currentName,
                    new ArrayList<>(readyQueue),
                    new LinkedHashMap<>(remaining),
                    new LinkedHashMap<>(waiting),
                    new LinkedHashMap<>(progress),
                    currentTime
            ));

            if (remaining.get(currentName) == 0) {
                completed++;
            }

            currentTime++;
        }

        return steps;
    }

    public static PerformanceMetrics getMetrics(List<Process> processes) {
        List<Process> list = new ArrayList<>();
        for (Process p : processes) {
            list.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
        }

        int n = list.size();
        int[] completionTime = new int[n + 1];
        int[] turnaroundTime = new int[n + 1];
        int[] waitingTime = new int[n + 1];
        int[] remaining = new int[n + 1];

        for (Process p : list) {
            remaining[p.pid] = p.burstTime;
        }

        int completed = 0;
        int currentTime = 0;

        while (completed < n) {
            Process current = null;

            for (Process p : list) {
                if (p.arrivalTime <= currentTime && remaining[p.pid] > 0) {
                    if (current == null || p.priority < current.priority) {
                        current = p;
                    } else if (p.priority == current.priority) {
                        if (p.arrivalTime < current.arrivalTime) {
                            current = p;
                        }
                    }
                }
            }

            if (current == null) {
                currentTime++;
                continue;
            }

            remaining[current.pid]--;
            currentTime++;

            if (remaining[current.pid] == 0) {
                completed++;
                completionTime[current.pid] = currentTime;
            }
        }

        double totalWT = 0;
        double totalTAT = 0;

        for (Process p : list) {
            turnaroundTime[p.pid] = completionTime[p.pid] - p.arrivalTime;
            waitingTime[p.pid] = turnaroundTime[p.pid] - p.burstTime;

            totalWT += waitingTime[p.pid];
            totalTAT += turnaroundTime[p.pid];
        }

        return new PerformanceMetrics(
                totalWT / n,
                totalTAT / n,
                currentTime
        );
    }
}