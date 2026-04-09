package org.example.engine;

import org.example.algorithms.FCFS;
import org.example.algorithms.PriorityScheduling;
import org.example.algorithms.RoundRobin;
import org.example.algorithms.SJF;
import org.example.model.PerformanceMetrics;
import org.example.model.Process;
import org.example.utils.RandomGenerator;

import java.util.List;
import java.util.Scanner;

public class ConsoleApp {

    public static void start() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n==========================================");
            System.out.println("     CPU Scheduling Simulator & Analysis");
            System.out.println("==========================================");
            System.out.println("1. View Scheduling Simulation");
            System.out.println("2. Performance Analysis & Comparison");
            System.out.println("3. Exit");

            System.out.print("\nEnter Your Choice: ");
            int choice = sc.nextInt();

            if (choice == 1) {
                System.out.print("Enter Number of Processes: ");
                int n = sc.nextInt();

                List<Process> list = RandomGenerator.generate(n);

                System.out.println("\n----------- Process Table -----------");
                System.out.printf("%-5s %-5s %-5s %-5s\n", "PID", "AT", "BT", "PR");

                for (Process p : list) {
                    System.out.printf("%-5s %-5d %-5d %-5d\n",
                            "P" + p.pid,
                            p.arrivalTime,
                            p.burstTime,
                            p.priority);
                }

                System.out.println("\nSelect Algorithm For Simulation");
                System.out.println("1. FCFS");
                System.out.println("2. SJF");
                System.out.println("3. Priority");
                System.out.println("4. Round Robin");

                System.out.print("\nEnter Your Choice: ");
                int algo = sc.nextInt();

                if (algo == 1) {
                    PerformanceMetrics pm = FCFS.getMetrics(list);
                    printMetrics("FCFS", pm);
                } else if (algo == 2) {
                    PerformanceMetrics pm = SJF.getMetrics(list);
                    printMetrics("SJF", pm);
                } else if (algo == 3) {
                    PerformanceMetrics pm = PriorityScheduling.getMetrics(list);
                    printMetrics("Priority Scheduling", pm);
                } else if (algo == 4) {
                    System.out.print("Enter Time Quantum: ");
                    int tq = sc.nextInt();
                    PerformanceMetrics pm = RoundRobin.getMetrics(list, tq);
                    printMetrics("Round Robin", pm);
                } else {
                    System.out.println("Invalid algorithm choice.");
                }
            }

            else if (choice == 2) {
                System.out.print("Enter Number of Processes: ");
                int n = sc.nextInt();

                System.out.print("Enter Time Quantum for Round Robin: ");
                int tq = sc.nextInt();

                ComparisonEngine.compareAllAndPrint(n, tq);
            }

            else if (choice == 3) {
                System.out.println("Exiting Simulator...");
                break;
            }

            else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private static void printMetrics(String algorithm, PerformanceMetrics pm) {
        System.out.println("\n========== SELECTED ALGORITHM ==========");
        System.out.println("Algorithm              : " + algorithm);
        System.out.printf("Average Waiting Time   : %.2f\n", pm.avgWaitingTime);
        System.out.printf("Average Turnaround Time: %.2f\n", pm.avgTurnaroundTime);
        System.out.println("Total Execution Time   : " + pm.totalExecutionTime);
    }
}