package org.example.utils;

import org.example.model.Process;
import java.util.*;

public class RandomGenerator {
    public static List<Process> generate(int n) {
        Random rand = new Random();
        List<Process> list = new ArrayList<>();

        for (int i = 1; i <= n; i++) {
            int at = rand.nextInt(5);
            int bt = rand.nextInt(9) + 1;
            int pr = rand.nextInt(5) + 1;
            list.add(new Process(i, at, bt, pr));
        }

        return list;
    }
}