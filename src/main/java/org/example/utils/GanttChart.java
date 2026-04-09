package org.example.utils;

import java.util.*;

public class GanttChart {

    public static void print(List<Integer> timeline, List<String> order) {

        System.out.println("\nGantt Chart:");

        for (String s : order)
            System.out.print("| " + s + " ");
        System.out.println("|");

        for (Integer t : timeline)
            System.out.print(t + "\t");

        System.out.println();
    }
}