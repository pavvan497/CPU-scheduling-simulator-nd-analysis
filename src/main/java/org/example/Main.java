package org.example;

import org.example.UI.CpuSchedulingUI;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new CpuSchedulingUI().setVisible(true);
        });
    }
}