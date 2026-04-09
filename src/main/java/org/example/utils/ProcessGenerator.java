package org.example.utils;

import org.example.model.Process;

import java.util.*;

public class ProcessGenerator {

    public static List<Process> generate(int n) {

        Random rand = new Random();
        List<Process> list = new ArrayList<>();

        for (int i = 1; i <= n; i++) {

            int at = rand.nextInt(10);     // 0-9
            int bt = rand.nextInt(9) + 1;  // 1-9
            int pr = rand.nextInt(5) + 1;  // 1-5

            list.add(new Process(i, at, bt, pr));
        }

        return list;
    }
}