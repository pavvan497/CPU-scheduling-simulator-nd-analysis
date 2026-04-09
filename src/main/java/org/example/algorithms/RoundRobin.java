package org.example.algorithms;

import org.example.model.PerformanceMetrics;
import org.example.model.Process;
import org.example.model.SimulationStep;

import java.util.*;

public class RoundRobin {

    public static List<SimulationStep> getSimulationSteps(List<Process> processes, int timeQuantum) {
        List<SimulationStep> steps = new ArrayList<>();

        List<Process> list = new ArrayList<>();
        for (Process p : processes) {
            list.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
        }

        list.sort(Comparator.comparingInt((Process p) -> p.arrivalTime).thenComparingInt(p -> p.pid));

        Map<String, Integer> remaining = new LinkedHashMap<>();
        Map<String, Integer> waiting = new LinkedHashMap<>();
        Map<String, Integer> progress = new LinkedHashMap<>();

        for (Process p : list) {
            String name = "P" + p.pid;
            remaining.put(name, p.burstTime);
            waiting.put(name, 0);
            progress.put(name, 0);
        }

        Queue<Process> queue = new LinkedList<>();
        boolean[] added = new boolean[list.size()];
        int completed = 0;
        int currentTime = 0;

        addArrivedProcesses(list, queue, added, currentTime);

        while (completed < list.size()) {

            if (queue.isEmpty()) {
                currentTime++;
                addArrivedProcesses(list, queue, added, currentTime);
                continue;
            }

            Process current = queue.poll();
            String currentName = "P" + current.pid;

            int runTime = Math.min(timeQuantum, remaining.get(currentName));

            for (int t = 0; t < runTime; t++) {

                remaining.put(currentName, remaining.get(currentName) - 1);

                int done = current.burstTime - remaining.get(currentName);
                int percent = (int) (((double) done / current.burstTime) * 100);
                progress.put(currentName, percent);

                currentTime++;

                addArrivedProcesses(list, queue, added, currentTime);

                List<String> readyQueue = new ArrayList<>();
                for (Process p : queue) {
                    readyQueue.add("P" + p.pid);
                }

                for (Process p : queue) {
                    String name = "P" + p.pid;
                    waiting.put(name, waiting.get(name) + 1);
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
                    break;
                }
            }

            if (remaining.get(currentName) > 0) {
                queue.add(current);
            }
        }

        return steps;
    }

    public static PerformanceMetrics getMetrics(List<Process> processes, int timeQuantum) {
        List<Process> list = new ArrayList<>();
        for (Process p : processes) {
            list.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
        }

        list.sort(Comparator.comparingInt((Process p) -> p.arrivalTime).thenComparingInt(p -> p.pid));

        int n = list.size();
        int[] remaining = new int[n + 1];
        int[] completionTime = new int[n + 1];
        int[] turnaroundTime = new int[n + 1];
        int[] waitingTime = new int[n + 1];

        for (Process p : list) {
            remaining[p.pid] = p.burstTime;
        }

        Queue<Process> queue = new LinkedList<>();
        boolean[] added = new boolean[n];
        int completed = 0;
        int currentTime = 0;

        addArrivedProcesses(list, queue, added, currentTime);

        while (completed < n) {

            if (queue.isEmpty()) {
                currentTime++;
                addArrivedProcesses(list, queue, added, currentTime);
                continue;
            }

            Process current = queue.poll();
            int runTime = Math.min(timeQuantum, remaining[current.pid]);

            currentTime += runTime;
            remaining[current.pid] -= runTime;

            addArrivedProcesses(list, queue, added, currentTime);

            if (remaining[current.pid] == 0) {
                completed++;
                completionTime[current.pid] = currentTime;
            } else {
                queue.add(current);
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

    private static void addArrivedProcesses(List<Process> list, Queue<Process> queue, boolean[] added, int currentTime) {
        for (int i = 0; i < list.size(); i++) {
            Process p = list.get(i);
            if (!added[i] && p.arrivalTime <= currentTime) {
                queue.add(p);
                added[i] = true;
            }
        }
    }
}