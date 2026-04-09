package org.example.UI;

import org.example.algorithms.FCFS;
import org.example.algorithms.PriorityScheduling;
import org.example.algorithms.RoundRobin;
import org.example.algorithms.SJF;
import org.example.engine.ComparisonEngine;
import org.example.model.PerformanceMetrics;
import org.example.model.Process;
import org.example.model.SimulationStep;
import org.example.utils.RandomGenerator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CpuSchedulingUI extends JFrame {

    private final CardLayout rootLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootLayout);
    private final DecimalFormat df = new DecimalFormat("0.00");

    private JComboBox<String> featureBox;
    private JComboBox<String> algorithmBox;
    private JComboBox<String> sourceBox;
    private JTextField processCountField;
    private JTextField timeQuantumField;

    private JLabel simAlgorithmValue;
    private JLabel simCpuValue;
    private JTextField avgWaitingField;
    private JTextField avgTurnaroundField;
    private JTextField totalExecutionField;
    private JTextArea readyQueueArea;
    private JTextArea processTableArea;

    private final JLabel[] priorityLabels = new JLabel[10];
    private final JLabel[] processLabels = new JLabel[10];
    private final JProgressBar[] statusBars = new JProgressBar[10];
    private final JLabel[] remainingLabels = new JLabel[10];
    private final JLabel[] waitingLabels = new JLabel[10];
    private JPanel processRowsPanel;

    private JTable comparisonTable;
    private DefaultTableModel comparisonModel;
    private JTextArea analysisSummaryArea;

    private javax.swing.Timer simulationTimer;
    private List<SimulationStep> currentSteps = new ArrayList<>();
    private List<Process> currentProcesses = new ArrayList<>();
    private int currentStepIndex = 0;
    private int currentProcessCount = 0;

    private final Color PANEL_BG = new Color(8, 12, 22);
    private final Color CARD_BG = new Color(17, 22, 34, 230);
    private final Color BORDER_COLOR = new Color(120, 140, 180, 100);
    private final Color FIELD_BG = new Color(225, 230, 235);
    private final Color BAR_COLOR = new Color(223, 136, 18);
    private final Color TEXT_WHITE = Color.WHITE;

    public CpuSchedulingUI() {
        setTitle("CPU Scheduling Simulator");
        setSize(1500, 900);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        rootPanel.add(createHomePage(), "HOME");
        rootPanel.add(createSimulationPage(), "SIMULATION");
        rootPanel.add(createAnalysisPage(), "ANALYSIS");

        setContentPane(rootPanel);
        rootLayout.show(rootPanel, "HOME");
    }

    private JPanel createHomePage() {
        BackgroundPanel panel = new BackgroundPanel();
        panel.setLayout(new BorderLayout());

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(35, 0, 0, 0));

        JLabel title = new JLabel("CPU Scheduling");
        title.setFont(new Font("Serif", Font.BOLD, 56));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Simulation and Analysis");
        subtitle.setFont(new Font("Serif", Font.ITALIC, 28));
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(title);
        center.add(Box.createVerticalStrut(12));
        center.add(subtitle);
        center.add(Box.createVerticalStrut(45));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setOpaque(true);
        formCard.setBackground(new Color(18, 22, 34, 220));
        formCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(120, 140, 180, 120), 1, true),
                new EmptyBorder(28, 35, 28, 35)
        ));
        formCard.setMaximumSize(new Dimension(820, 420));
        formCard.setPreferredSize(new Dimension(820, 420));
        formCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 14, 12, 14);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("SansSerif", Font.BOLD, 24);
        Font inputFont = new Font("SansSerif", Font.PLAIN, 22);

        featureBox = new JComboBox<>(new String[]{"Simulation", "Comparison"});
        algorithmBox = new JComboBox<>(new String[]{"FCFS", "Round Robin", "Shortest Job First", "Priority Scheduling"});
        JTextField sourceField = new JTextField("Random Generator");
        sourceField.setEditable(false);
        processCountField = new JTextField("5");
        timeQuantumField = new JTextField("2");

        styleInput(featureBox, inputFont, 300, 42);
        styleInput(algorithmBox, inputFont, 300, 42);
        styleTextField(sourceField, inputFont, 300, 42);
        styleTextField(processCountField, inputFont, 300, 42);
        styleTextField(timeQuantumField, inputFont, 300, 42);

        addFormRow(formCard, gbc, 0, "Feature:", featureBox, labelFont);
        addFormRow(formCard, gbc, 1, "Algorithm:", algorithmBox, labelFont);
        addFormRow(formCard, gbc, 2, "Source:", sourceField, labelFont);
        addFormRow(formCard, gbc, 3, "# of Process:", processCountField, labelFont);
        addFormRow(formCard, gbc, 4, "Time Quantum:", timeQuantumField, labelFont);

        JLabel hint = new JLabel("Processes: 1 to 10   |   Time quantum used for Round Robin");
        hint.setForeground(new Color(220, 225, 235));
        hint.setFont(new Font("SansSerif", Font.PLAIN, 17));
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        formCard.add(hint, gbc);

        center.add(formCard);
        center.add(Box.createVerticalStrut(28));

        JButton startButton = createButton("Start", 200, 55);
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> openSelectedFeature());
        center.add(startButton);

        panel.add(center, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 18));
        south.setOpaque(false);
        JButton teamButton = createButton("Team Info", 130, 42);
        teamButton.addActionListener(e -> showTeamInfo());
        south.add(teamButton);
        panel.add(south, BorderLayout.SOUTH);

        return panel;
    }
    private void showTeamInfo() {
        String info = """
            Team Information

            1. Pawan Yadav
               Contact No: 9876543210

            2. Aryan Pawar
               Contact No: 98xxxxxx12

            3. Aditya Pardeshi
               Contact No: 97xxxxxx34

            College: VIT Pune
            Department: ENTC
            """;

        JOptionPane.showMessageDialog(
                this,
                info,
                "Team Info",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private JPanel createSimulationPage() {
        BackgroundPanel panel = new BackgroundPanel();
        panel.setLayout(new BorderLayout(0, 18));
        panel.setBorder(new EmptyBorder(18, 20, 20, 20));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("CPU Scheduling Project - Process Simulation");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        topBar.add(title, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton replayButton = createButton("Replay", 120, 40);
        replayButton.addActionListener(e -> replaySimulation());

        JButton analysisButton = createButton("Go To Analysis", 180, 40);
        analysisButton.addActionListener(e -> {
            if (simulationTimer != null) simulationTimer.stop();
            loadAnalysisWithCurrentProcesses();
            rootLayout.show(rootPanel, "ANALYSIS");
        });

        JButton backButton = createButton("Back", 105, 40);
        backButton.addActionListener(e -> {
            if (simulationTimer != null) simulationTimer.stop();
            rootLayout.show(rootPanel, "HOME");
        });

        buttonPanel.add(replayButton);
        buttonPanel.add(analysisButton);
        buttonPanel.add(backButton);
        topBar.add(buttonPanel, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                createSimulationLeftPanel(), createSimulationRightPanel());
        splitPane.setResizeWeight(0.28);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);

        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSimulationLeftPanel() {
        JPanel left = new JPanel();
        left.setOpaque(true);
        left.setBackground(PANEL_BG);
        left.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(24, 24, 24, 24)
        ));
        left.setPreferredSize(new Dimension(390, 760));
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        Font headingFont = new Font("SansSerif", Font.BOLD, 20);

        simAlgorithmValue = createValueBadge("FCFS", 260, 42);
        simCpuValue = createValueBadge("P1", 140, 42);

        left.add(createInfoRow("Algorithm", simAlgorithmValue, headingFont));
        left.add(Box.createVerticalStrut(18));
        left.add(createInfoRow("CPU", simCpuValue, headingFont));
        left.add(Box.createVerticalStrut(32));

        avgWaitingField = createMetricField();
        avgTurnaroundField = createMetricField();
        totalExecutionField = createMetricField();

        left.add(createMetricRow("Average Waiting Time", avgWaitingField));
        left.add(Box.createVerticalStrut(18));
        left.add(createMetricRow("Average Turnaround Time", avgTurnaroundField));
        left.add(Box.createVerticalStrut(18));
        left.add(createMetricRow("Total Execution Time", totalExecutionField));
        left.add(Box.createVerticalStrut(28));

        JLabel queueLabel = new JLabel("Ready Queue");
        queueLabel.setForeground(Color.WHITE);
        queueLabel.setFont(new Font("Serif", Font.BOLD | Font.ITALIC, 21));
        queueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(queueLabel);
        left.add(Box.createVerticalStrut(10));

        readyQueueArea = new JTextArea(6, 20);
        readyQueueArea.setLineWrap(true);
        readyQueueArea.setWrapStyleWord(true);
        readyQueueArea.setText("Empty");
        readyQueueArea.setEditable(false);
        readyQueueArea.setFont(new Font("SansSerif", Font.BOLD, 18));
        readyQueueArea.setBackground(FIELD_BG);
        readyQueueArea.setForeground(new Color(20, 20, 20));
        readyQueueArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane queueScroll = new JScrollPane(readyQueueArea);
        queueScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        queueScroll.setMaximumSize(new Dimension(335, 145));
        queueScroll.setPreferredSize(new Dimension(335, 145));
        queueScroll.setBorder(new LineBorder(new Color(180, 180, 180), 1, true));

        left.add(queueScroll);
        left.add(Box.createVerticalGlue());

        return left;
    }

    private JPanel createSimulationRightPanel() {
        JPanel outer = new JPanel(new BorderLayout(0, 16));
        outer.setOpaque(true);
        outer.setBackground(PANEL_BG);
        outer.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.X_AXIS));
        header.setBorder(new EmptyBorder(4, 0, 4, 0));

        JLabel h1 = createHeaderLabel("Priority");
        JLabel h2 = createHeaderLabel("Process");
        JLabel h3 = createHeaderLabel("Status Bar");
        JLabel h4 = createHeaderLabel("Remaining Burst Time");
        JLabel h5 = createHeaderLabel("Waiting Time");

        h1.setPreferredSize(new Dimension(90, 34));
        h1.setMinimumSize(new Dimension(90, 34));
        h1.setMaximumSize(new Dimension(90, 34));

        h2.setPreferredSize(new Dimension(110, 34));
        h2.setMinimumSize(new Dimension(110, 34));
        h2.setMaximumSize(new Dimension(110, 34));

        h3.setPreferredSize(new Dimension(370, 34));
        h3.setMinimumSize(new Dimension(370, 34));
        h3.setMaximumSize(new Dimension(370, 34));

        h4.setPreferredSize(new Dimension(190, 34));
        h4.setMinimumSize(new Dimension(190, 34));
        h4.setMaximumSize(new Dimension(190, 34));

        h5.setPreferredSize(new Dimension(150, 34));
        h5.setMinimumSize(new Dimension(150, 34));
        h5.setMaximumSize(new Dimension(150, 34));

        header.add(Box.createHorizontalStrut(26));   // moves header slightly right
        header.add(h1);
        header.add(Box.createHorizontalStrut(14));
        header.add(h2);
        header.add(Box.createHorizontalStrut(14));
        header.add(h3);
        header.add(Box.createHorizontalStrut(14));
        header.add(h4);
        header.add(Box.createHorizontalStrut(14));
        header.add(h5);

        outer.add(header, BorderLayout.NORTH);

        processRowsPanel = new JPanel();
        processRowsPanel.setOpaque(true);
        processRowsPanel.setBackground(PANEL_BG);
        processRowsPanel.setLayout(new BoxLayout(processRowsPanel, BoxLayout.Y_AXIS));
        processRowsPanel.setBorder(new EmptyBorder(4, 0, 10, 0));

        for (int i = 0; i < 10; i++) {
            priorityLabels[i] = createCellLabel("-");
            processLabels[i] = createCellLabel("P" + (i + 1));
            statusBars[i] = new JProgressBar(0, 100);
            styleProgressBar(statusBars[i]);
            remainingLabels[i] = createCellLabel("0 ms");
            waitingLabels[i] = createCellLabel("0 ms");

            priorityLabels[i].setHorizontalAlignment(SwingConstants.CENTER);
            processLabels[i].setHorizontalAlignment(SwingConstants.CENTER);
            remainingLabels[i].setHorizontalAlignment(SwingConstants.CENTER);
            waitingLabels[i].setHorizontalAlignment(SwingConstants.CENTER);

            priorityLabels[i].setPreferredSize(new Dimension(90, 34));
            priorityLabels[i].setMinimumSize(new Dimension(90, 34));
            priorityLabels[i].setMaximumSize(new Dimension(90, 34));

            processLabels[i].setPreferredSize(new Dimension(110, 34));
            processLabels[i].setMinimumSize(new Dimension(110, 34));
            processLabels[i].setMaximumSize(new Dimension(110, 34));

            statusBars[i].setPreferredSize(new Dimension(370, 28));
            statusBars[i].setMinimumSize(new Dimension(370, 28));
            statusBars[i].setMaximumSize(new Dimension(370, 28));

            remainingLabels[i].setPreferredSize(new Dimension(190, 34));
            remainingLabels[i].setMinimumSize(new Dimension(190, 34));
            remainingLabels[i].setMaximumSize(new Dimension(190, 34));

            waitingLabels[i].setPreferredSize(new Dimension(150, 34));
            waitingLabels[i].setMinimumSize(new Dimension(150, 34));
            waitingLabels[i].setMaximumSize(new Dimension(150, 34));

            JPanel row = new JPanel();
            row.setOpaque(false);
            row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
            row.setBorder(new EmptyBorder(14, 26, 14, 0)); // same shift as header

            row.add(priorityLabels[i]);
            row.add(Box.createHorizontalStrut(14));
            row.add(processLabels[i]);
            row.add(Box.createHorizontalStrut(14));
            row.add(statusBars[i]);
            row.add(Box.createHorizontalStrut(14));
            row.add(remainingLabels[i]);
            row.add(Box.createHorizontalStrut(14));
            row.add(waitingLabels[i]);

            processRowsPanel.add(row);
        }

        JScrollPane scrollPane = new JScrollPane(
                processRowsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(null);
        scrollPane.setOpaque(true);
        scrollPane.setBackground(PANEL_BG);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(PANEL_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);

        outer.add(scrollPane, BorderLayout.CENTER);

        return outer;
    }

    private JPanel createAnalysisPage() {
        BackgroundPanel panel = new BackgroundPanel();
        panel.setLayout(new BorderLayout(0, 18));
        panel.setBorder(new EmptyBorder(18, 20, 20, 20));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel analysisTitleLabel = new JLabel("CPU Scheduling Project - Analysis / Comparison");
        analysisTitleLabel.setForeground(Color.WHITE);
        analysisTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        topBar.add(analysisTitleLabel, BorderLayout.WEST);

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightButtons.setOpaque(false);

        JButton simulationButton = createButton("Go To Simulation", 180, 40);
        simulationButton.addActionListener(e -> rootLayout.show(rootPanel, "SIMULATION"));

        JButton backButton = createButton("Back", 105, 40);
        backButton.addActionListener(e -> rootLayout.show(rootPanel, "HOME"));

        rightButtons.add(simulationButton);
        rightButtons.add(backButton);
        topBar.add(rightButtons, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(4, 4, 25, 4));

        comparisonModel = new DefaultTableModel(
                new Object[]{"Algorithm", "Avg Waiting Time", "Avg Turnaround Time", "Total Time"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        comparisonTable = new JTable(comparisonModel);
        comparisonTable.setRowHeight(36);
        comparisonTable.setFont(new Font("SansSerif", Font.PLAIN, 18));
        comparisonTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 18));
        comparisonTable.getTableHeader().setBackground(new Color(35, 45, 65));
        comparisonTable.getTableHeader().setForeground(Color.WHITE);
        comparisonTable.setBackground(new Color(240, 243, 247));
        comparisonTable.setForeground(Color.BLACK);
        comparisonTable.setGridColor(new Color(210, 210, 210));
        comparisonTable.setFillsViewportHeight(true);

        DefaultTableCellRenderer centerRenderer = (DefaultTableCellRenderer) comparisonTable.getDefaultRenderer(Object.class);
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        comparisonTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        comparisonTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        comparisonTable.getColumnModel().getColumn(2).setPreferredWidth(250);
        comparisonTable.getColumnModel().getColumn(3).setPreferredWidth(180);

        JScrollPane tableScroll = new JScrollPane(comparisonTable);
        tableScroll.setPreferredSize(new Dimension(1200, 220));
        tableScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        tableScroll.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 8, 8, 8)
        ));
        content.add(tableScroll);
        content.add(Box.createVerticalStrut(16));

        JPanel processCard = new JPanel(new BorderLayout(0, 10));
        processCard.setBackground(CARD_BG);
        processCard.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));
        processCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 205));

        JLabel processTitle = new JLabel("Generated Process Table");
        processTitle.setForeground(Color.WHITE);
        processTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        processCard.add(processTitle, BorderLayout.NORTH);

        processTableArea = new JTextArea(6, 20);
        processTableArea.setEditable(false);
        processTableArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        processTableArea.setBackground(FIELD_BG);
        processTableArea.setForeground(Color.BLACK);
        processTableArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane processScroll = new JScrollPane(processTableArea);
        processScroll.setPreferredSize(new Dimension(1200, 145));
        processScroll.setBorder(new LineBorder(new Color(180, 180, 180), 1, true));
        processCard.add(processScroll, BorderLayout.CENTER);

        content.add(processCard);
        content.add(Box.createVerticalStrut(16));

        JPanel summaryCard = new JPanel(new BorderLayout(0, 10));
        summaryCard.setBackground(CARD_BG);
        summaryCard.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));
        summaryCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        JLabel summaryTitle = new JLabel("Final Analysis");
        summaryTitle.setForeground(Color.WHITE);
        summaryTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        summaryCard.add(summaryTitle, BorderLayout.NORTH);

        analysisSummaryArea = new JTextArea();
        analysisSummaryArea.setEditable(false);
        analysisSummaryArea.setLineWrap(true);
        analysisSummaryArea.setWrapStyleWord(true);
        analysisSummaryArea.setFont(new Font("SansSerif", Font.PLAIN, 18));
        analysisSummaryArea.setBackground(CARD_BG);
        analysisSummaryArea.setForeground(Color.WHITE);
        analysisSummaryArea.setBorder(new EmptyBorder(10, 8, 10, 8));

        JScrollPane summaryScroll = new JScrollPane(analysisSummaryArea);
        summaryScroll.setBorder(null);
        summaryScroll.getViewport().setBackground(CARD_BG);
        summaryScroll.setPreferredSize(new Dimension(1200, 185));
        summaryScroll.getVerticalScrollBar().setUnitIncrement(16);
        summaryCard.add(summaryScroll, BorderLayout.CENTER);

        content.add(summaryCard);

        JScrollPane pageScroll = new JScrollPane(
                content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        pageScroll.setBorder(null);
        pageScroll.getViewport().setOpaque(false);
        pageScroll.setOpaque(false);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);

        panel.add(pageScroll, BorderLayout.CENTER);
        return panel;
    }

    private void openSelectedFeature() {
        int n = parsePositive(processCountField.getText().trim(), "process count");
        int tq = parsePositive(timeQuantumField.getText().trim(), "time quantum");
        if (n == -1 || tq == -1) return;

        if (n < 1 || n > 10) {
            JOptionPane.showMessageDialog(this, "Please enter process count between 1 and 10.");
            return;
        }

        currentProcessCount = n;
        currentProcesses = RandomGenerator.generate(n);

        if ("Simulation".equals(featureBox.getSelectedItem())) {
            loadSimulation(currentProcesses, tq);
            rootLayout.show(rootPanel, "SIMULATION");
        } else {
            loadAnalysis(currentProcesses, tq);
            rootLayout.show(rootPanel, "ANALYSIS");
        }
    }

    private void loadSimulation(List<Process> processes, int timeQuantum) {
        if (simulationTimer != null) simulationTimer.stop();

        String algorithm = (String) algorithmBox.getSelectedItem();
        simAlgorithmValue.setText(shortAlgoName(algorithm));
        clearRows();
        showInitialRows(processes);

        avgWaitingField.setText("");
        avgTurnaroundField.setText("");
        totalExecutionField.setText("");


        currentSteps = getStepsByAlgorithm(processes, algorithm, timeQuantum);
        currentStepIndex = 0;
        startTimer();
    }

    private void replaySimulation() {
        if (currentProcesses == null || currentProcesses.isEmpty()) return;
        int tq = parsePositive(timeQuantumField.getText().trim(), "time quantum");
        if (tq == -1) return;
        loadSimulation(currentProcesses, tq);
    }

    private void startTimer() {
        if (simulationTimer != null) simulationTimer.stop();

        simulationTimer = new javax.swing.Timer(700, e -> {
            if (currentStepIndex >= currentSteps.size()) {
                simulationTimer.stop();

                simCpuValue.setText("Completed");
                readyQueueArea.setText("Empty");

                // 🔥 ADD THIS PART
                String algorithm = (String) algorithmBox.getSelectedItem();
                int tq = parsePositive(timeQuantumField.getText().trim(), "time quantum");

                PerformanceMetrics metrics = getMetricsByAlgorithm(currentProcesses, algorithm, tq);

                avgWaitingField.setText(df.format(metrics.avgWaitingTime) + " ms");
                avgTurnaroundField.setText(df.format(metrics.avgTurnaroundTime) + " ms");
                totalExecutionField.setText(metrics.totalExecutionTime + " ms");

                return;
            }

            SimulationStep step = currentSteps.get(currentStepIndex);
            updateSimulationUI(step);
            currentStepIndex++;
        });

        simulationTimer.start();
    }

    private void updateSimulationUI(SimulationStep step) {
        simCpuValue.setText(step.currentCpu);
        readyQueueArea.setText(formatQueue(step.readyQueue));

        for (int i = 0; i < currentProcessCount; i++) {
            Process p = currentProcesses.get(i);
            String name = "P" + p.pid;

            processLabels[i].setText(name);
            priorityLabels[i].setText(String.valueOf(p.priority));
            statusBars[i].setValue(step.progress.getOrDefault(name, 0));
            remainingLabels[i].setText(step.remainingBurst.getOrDefault(name, 0) + " ms");
            waitingLabels[i].setText(step.waitingTime.getOrDefault(name, 0) + " ms");
        }
    }

    private void loadAnalysisWithCurrentProcesses() {
        int tq = parsePositive(timeQuantumField.getText().trim(), "time quantum");
        if (tq == -1) return;

        if (currentProcesses == null || currentProcesses.isEmpty()) {
            int n = parsePositive(processCountField.getText().trim(), "process count");
            if (n == -1) return;
            currentProcesses = RandomGenerator.generate(n);
        }

        loadAnalysis(currentProcesses, tq);
    }

    private void loadAnalysis(List<Process> processes, int timeQuantum) {
        fillProcessTable(processes);
        comparisonModel.setRowCount(0);

        List<ComparisonEngine.AlgorithmResult> results = ComparisonEngine.compareAll(processes, timeQuantum);
        for (ComparisonEngine.AlgorithmResult result : results) {
            comparisonModel.addRow(new Object[]{
                    result.algorithmName,
                    df.format(result.metrics.avgWaitingTime) + " ms",
                    df.format(result.metrics.avgTurnaroundTime) + " ms",
                    result.metrics.totalExecutionTime + " ms"
            });
        }

        ComparisonEngine.AlgorithmResult bestWaiting = ComparisonEngine.getBestByWaitingTime(results);
        ComparisonEngine.AlgorithmResult bestTurnaround = ComparisonEngine.getBestByTurnaroundTime(results);

        String overallBest;
        if (bestWaiting.algorithmName.equals(bestTurnaround.algorithmName)) {
            overallBest = bestWaiting.algorithmName;
        } else {
            overallBest = bestWaiting.algorithmName + " / " + bestTurnaround.algorithmName;
        }

        analysisSummaryArea.setText(
                "Same generated process set is used for fair comparison.\n\n" +
                        "Best Average Waiting Time : " + bestWaiting.algorithmName + "\n" +
                        "Best Average Turnaround Time : " + bestTurnaround.algorithmName + "\n" +
                        "Overall Best Choice : " + overallBest + "\n\n" +
                        "Quick Conclusion:\n" +
                        "• FCFS is simple and easy to implement.\n" +
                        "• SJF is strong for shorter jobs and often reduces waiting time.\n" +
                        "• Priority Scheduling is useful when process importance matters.\n" +
                        "• Round Robin is best for fairness and time-sharing environments."
        );

        analysisSummaryArea.setCaretPosition(0); // fixes top text cut issue
    }

    private List<SimulationStep> getStepsByAlgorithm(List<Process> processes, String algorithm, int tq) {
        return switch (algorithm) {
            case "FCFS" -> FCFS.getSimulationSteps(processes);
            case "Shortest Job First" -> SJF.getSimulationSteps(processes);
            case "Priority Scheduling" -> PriorityScheduling.getSimulationSteps(processes);
            case "Round Robin" -> RoundRobin.getSimulationSteps(processes, tq);
            default -> FCFS.getSimulationSteps(processes);
        };
    }

    private PerformanceMetrics getMetricsByAlgorithm(List<Process> processes, String algorithm, int tq) {
        return switch (algorithm) {
            case "FCFS" -> FCFS.getMetrics(processes);
            case "Shortest Job First" -> SJF.getMetrics(processes);
            case "Priority Scheduling" -> PriorityScheduling.getMetrics(processes);
            case "Round Robin" -> RoundRobin.getMetrics(processes, tq);
            default -> FCFS.getMetrics(processes);
        };
    }

    private void fillProcessTable(List<Process> processes) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-6s %-6s %-6s\n", "PID", "AT", "BT", "PR"));
        sb.append("-----------------------------\n");
        for (Process p : processes) {
            sb.append(String.format("%-6s %-6d %-6d %-6d\n", "P" + p.pid, p.arrivalTime, p.burstTime, p.priority));
        }
        processTableArea.setText(sb.toString());
        processTableArea.setCaretPosition(0);
    }

    private void showInitialRows(List<Process> processes) {
        for (int i = 0; i < 10; i++) {
            boolean visible = i < processes.size();
            priorityLabels[i].setVisible(visible);
            processLabels[i].setVisible(visible);
            statusBars[i].setVisible(visible);
            remainingLabels[i].setVisible(visible);
            waitingLabels[i].setVisible(visible);

            if (visible) {
                Process p = processes.get(i);
                priorityLabels[i].setText(String.valueOf(p.priority));
                processLabels[i].setText("P" + p.pid);
                statusBars[i].setValue(0);
                remainingLabels[i].setText(p.burstTime + " ms");
                waitingLabels[i].setText("0 ms");
            }
        }

        simCpuValue.setText("Waiting");
        readyQueueArea.setText("Empty");
        processRowsPanel.revalidate();
        processRowsPanel.repaint();
    }

    private int parsePositive(String text, String fieldName) {
        try {
            int value = Integer.parseInt(text);
            if (value <= 0) throw new NumberFormatException();
            return value;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid " + fieldName + ". Please enter a positive integer.");
            return -1;
        }
    }

    private String formatQueue(List<String> queue) {
        if (queue == null || queue.isEmpty()) return "Empty";
        return String.join(" -> ", queue);
    }

    private String shortAlgoName(String algorithm) {
        return switch (algorithm) {
            case "Shortest Job First" -> "SJF";
            case "Priority Scheduling" -> "Priority";
            default -> algorithm;
        };
    }

    private JPanel createInfoRow(String title, JLabel valueLabel, Font titleFont) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title + ":");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(titleFont);
        titleLabel.setPreferredSize(new Dimension(125, 42));

        row.add(titleLabel);
        row.add(valueLabel);
        return row;
    }

    private JPanel createMetricRow(String title, JTextField field) {
        JPanel row = new JPanel(new BorderLayout(10, 8));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(350, 80));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(title + ":");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 22));

        row.add(label, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private JTextField createMetricField() {
        JTextField field = new JTextField();
        field.setEditable(false);
        field.setFont(new Font("SansSerif", Font.BOLD, 17));
        field.setBackground(FIELD_BG);
        field.setForeground(Color.BLACK);
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(170, 170, 170), 1, true),
                new EmptyBorder(7, 12, 7, 12)
        ));
        field.setMaximumSize(new Dimension(280, 44));
        return field;
    }

    private JLabel createHeaderLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        return label;
    }

    private JLabel createCellLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        return label;
    }

    private JLabel createValueBadge(String text, int width, int height) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setBackground(new Color(145, 145, 150));
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        label.setBorder(new EmptyBorder(0, 14, 0, 12));
        label.setPreferredSize(new Dimension(width, height));
        return label;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent input, Font labelFont) {
        JLabel label = new JLabel(labelText);
        label.setForeground(Color.WHITE);
        label.setFont(labelFont);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(input, gbc);
    }

    private void styleInput(JComboBox<String> box, Font font, int width, int height) {
        box.setFont(font);
        box.setPreferredSize(new Dimension(width, height));
        box.setBackground(Color.WHITE);
        box.setForeground(Color.BLACK);
    }

    private void styleTextField(JTextField field, Font font, int width, int height) {
        field.setFont(font);
        field.setPreferredSize(new Dimension(width, height));
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(180, 180, 180), 1, true),
                new EmptyBorder(5, 10, 5, 10)
        ));
    }

    private void styleProgressBar(JProgressBar bar) {
        bar.setPreferredSize(new Dimension(370, 28));
        bar.setMinimumSize(new Dimension(370, 28));
        bar.setMaximumSize(new Dimension(370, 28));
        bar.setBorderPainted(true);
        bar.setBackground(new Color(235, 235, 235));
        bar.setForeground(BAR_COLOR);
        bar.setStringPainted(false);
        bar.setBorder(new LineBorder(new Color(185, 185, 185), 1, true));
    }

    private JButton createButton(String text, int width, int height) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(width, height));
        button.setBackground(new Color(232, 236, 242));
        button.setForeground(new Color(20, 20, 20));
        button.setBorder(new CompoundBorder(
                new LineBorder(new Color(160, 170, 185), 1, true),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return button;
    }

    private void clearRows() {
        for (int i = 0; i < 10; i++) {
            statusBars[i].setValue(0);
            remainingLabels[i].setText("");
            waitingLabels[i].setText("");
        }
    }

    static class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gp = new GradientPaint(0, 0, new Color(7, 10, 20), getWidth(), getHeight(), new Color(3, 4, 10));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(new Color(180, 180, 180, 22));
            for (int i = 0; i < 28; i++) {
                g2.drawArc(-250 + i * 22, -170 + i * 11, 980, 980, 20, 110);
            }
        }
    }
}