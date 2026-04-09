# CPU Scheduling Simulator and Analysis

A Java-based project that simulates and analyzes major CPU Scheduling Algorithms used in Operating Systems.  
This project helps visualize process execution and compare algorithm performance using important metrics like Waiting Time and Turnaround Time.

---

## Features

- Simulation of CPU Scheduling Algorithms
    - FCFS (First Come First Serve)
    - SJF (Shortest Job First)
    - Priority Scheduling
    - Round Robin
- Process execution flow visualization
- Gantt Chart representation
- Performance analysis of each algorithm
- Comparison of all algorithms
- Displays:
    - Waiting Time
    - Turnaround Time
    - Average Waiting Time
    - Average Turnaround Time

---

## Why This Project

CPU scheduling is one of the core concepts of Operating Systems.  
This project was built to understand how different scheduling algorithms behave for the same set of processes and how their performance changes based on execution order.

It is useful for:
- Operating System learning
- Algorithm comparison
- Demonstration during project viva
- Understanding scheduling metrics practically

---

## Technologies Used

- Java
- Object-Oriented Programming
- Data Structures
- IntelliJ IDEA

---

## Algorithms Implemented

### 1. FCFS
Processes are executed in the order in which they arrive.

### 2. SJF
The process with the smallest burst time is executed first.

### 3. Priority Scheduling
The process with the highest priority is executed before others.

### 4. Round Robin
Each process gets CPU time for a fixed time quantum in cyclic order.

---

## Input Parameters

The simulator takes process-related inputs such as:
- Process ID
- Arrival Time
- Burst Time
- Priority

---

## Output Parameters

The project calculates and displays:
- Completion Time
- Waiting Time
- Turnaround Time
- Average Waiting Time
- Average Turnaround Time

---

## Project Flow

1. User selects a scheduling algorithm
2. Process data is provided
3. Algorithm schedules the processes
4. Execution order is simulated
5. Performance metrics are calculated
6. Results are shown for analysis and comparison

---

## Learning Outcomes

Through this project, I learned:
- How CPU scheduling works internally
- How different algorithms affect execution efficiency
- How to calculate scheduling metrics
- How to design a simulation-based Java project

---

## Future Improvements

- Better GUI design
- Random process generation
- More detailed animation of execution
- Support for I/O-bound process simulation
- Export results for analysis

---

## Screenshots

### Home Screen
![Home Screen](screenshots/home.png)

### Simulation Output
![Simulation Output](screenshots/simulation.png)

### Algorithm Comparison
![Algorithm Comparison](screenshots/comparison.png)

## How to Run

1. Clone the repository
2. Open the project in IntelliJ IDEA
3. Compile and run the main Java file
4. Select the required scheduling algorithm
5. Enter process details and observe results

---

## Author

**Pawan Yadav & Aditya Pardeshi**  
VIT Pune, ENTC

---

## Repository Purpose

This repository is created for academic learning, project demonstration, and version control using GitHub.