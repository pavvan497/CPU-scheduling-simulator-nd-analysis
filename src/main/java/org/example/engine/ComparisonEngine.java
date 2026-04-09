package org.example.engine;

import org.example.algorithms.FCFS;
import org.example.algorithms.PriorityScheduling;
import org.example.algorithms.RoundRobin;
import org.example.algorithms.SJF;
import org.example.model.PerformanceMetrics;
import org.example.model.Process;
import org.example.utils.RandomGenerator;

import java.util.ArrayList;
import java.util.List;

public class ComparisonEngine {

    public static List<Process> generateProcesses(int n) {
        return RandomGenerator.generate(n);
    }

    public static List<AlgorithmResult> compareAll(List<Process> processList, int timeQuantum) {
        List<AlgorithmResult> results = new ArrayList<>();

        PerformanceMetrics fcfsMetrics = FCFS.getMetrics(processList);
        PerformanceMetrics sjfMetrics = SJF.getMetrics(processList);
        PerformanceMetrics priorityMetrics = PriorityScheduling.getMetrics(processList);
        PerformanceMetrics rrMetrics = RoundRobin.getMetrics(processList, timeQuantum);

        results.add(new AlgorithmResult("FCFS", fcfsMetrics));
        results.add(new AlgorithmResult("SJF", sjfMetrics));
        results.add(new AlgorithmResult("Priority", priorityMetrics));
        results.add(new AlgorithmResult("Round Robin", rrMetrics));

        return results;
    }

    public static void compareAllAndPrint(int n, int timeQuantum) {
        List<Process> processList = RandomGenerator.generate(n);

        System.out.println("\n=========== GENERATED PROCESS TABLE ===========");
        System.out.printf("%-5s %-8s %-8s %-8s\n", "PID", "AT", "BT", "PR");

        for (Process p : processList) {
            System.out.printf("%-5s %-8d %-8d %-8d\n",
                    "P" + p.pid,
                    p.arrivalTime,
                    p.burstTime,
                    p.priority);
        }

        List<AlgorithmResult> results = compareAll(processList, timeQuantum);

        System.out.println("\n================ COMPARISON TABLE ================");
        System.out.printf("%-18s %-20s %-22s %-18s\n",
                "Algorithm", "Avg Waiting Time", "Avg Turnaround Time", "Total Time");

        for (AlgorithmResult result : results) {
            System.out.printf("%-18s %-20.2f %-22.2f %-18d\n",
                    result.algorithmName,
                    result.metrics.avgWaitingTime,
                    result.metrics.avgTurnaroundTime,
                    result.metrics.totalExecutionTime);
        }

        AlgorithmResult bestWaiting = getBestByWaitingTime(results);
        AlgorithmResult bestTurnaround = getBestByTurnaroundTime(results);

        System.out.println("\n================ BEST RESULTS =================");
        System.out.println("Best Avg Waiting Time     : " + bestWaiting.algorithmName);
        System.out.println("Best Avg Turnaround Time  : " + bestTurnaround.algorithmName);
    }

    public static AlgorithmResult getBestByWaitingTime(List<AlgorithmResult> results) {
        AlgorithmResult best = results.get(0);

        for (AlgorithmResult result : results) {
            if (result.metrics.avgWaitingTime < best.metrics.avgWaitingTime) {
                best = result;
            }
        }

        return best;
    }

    public static AlgorithmResult getBestByTurnaroundTime(List<AlgorithmResult> results) {
        AlgorithmResult best = results.get(0);

        for (AlgorithmResult result : results) {
            if (result.metrics.avgTurnaroundTime < best.metrics.avgTurnaroundTime) {
                best = result;
            }
        }

        return best;
    }

    public static class AlgorithmResult {
        public String algorithmName;
        public PerformanceMetrics metrics;

        public AlgorithmResult(String algorithmName, PerformanceMetrics metrics) {
            this.algorithmName = algorithmName;
            this.metrics = metrics;
        }
    }
}