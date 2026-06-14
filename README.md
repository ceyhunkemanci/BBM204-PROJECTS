# BBM204 Programming Assignments

This repository contains Java programming assignments prepared for the BBM204 course. Each assignment is stored in its own folder together with its PDF specification, source code, and any available sample input/output files.

## Project Structure

```text
.
├── PA1/  Sorting algorithms and performance analysis
├── PA2/  MediPlan diagnostic planner
├── PA3/  Aetheria City graph problems
└── PA4/  Launch timeline and transit route planner
```

## Requirements

- Java JDK 8 or newer
- Terminal/command line
- PA1 additionally requires the XChart library and the `all_stocks_5yr.csv` dataset.

## PA1 - Sorting Performance Analysis

PA1 compares the running times of different sorting algorithms on random, sorted, and reverse-sorted input data.

Implemented algorithms:

- Quick Sort
- Insertion Sort
- Merge Sort
- Shell Sort
- Radix Sort

Since `Main.java` uses `package src;`, compilation should be done with the `-d` option. By default, the program looks for `all_stocks_5yr.csv` in the current working directory.

```bash
cd PA1
javac -cp "xchart.jar:." -d . *.java
java -cp "xchart.jar:." src.Main
```

Note: On macOS/Linux, the classpath separator is `:`. On Windows, use `;` instead.

When the program runs, it prints timing tables to the terminal and generates performance charts as PNG files.

## PA2 - MediPlan Intelligent Diagnostic Planner

PA2 reads diagnostic catalogues and diagnostic requests from XML files, then computes cost and patient burden values using dynamic programming.

Main files:

- `Main.java`
- `DiagnosticCatalogue.java`
- `DiagnosticRequest.java`
- `MediPlanDP.java`
- `SampleIO/` sample XML files and expected output files

Compile and run:

```bash
cd PA2
javac *.java
java Main SampleIO/diagnostic_catalogue_simple.xml SampleIO/diagnostic_requests_simple.xml
```

To run with the full sample data:

```bash
java Main SampleIO/diagnostic_catalogue_full.xml SampleIO/diagnostic_requests_full.xml
```

## PA3 - Aetheria City Graph Problems

PA3 applies several graph algorithms on a city infrastructure scenario.

Covered parts:

- Power grid connectivity and minimum spanning tree
- Boot dependency ordering and cycle detection
- Strongly connected components for secure communication hubs
- DFS/BFS reachability analysis for bio-leak containment

The main entry point is `AetheriaCity.java`. The program expects the XML file name without the extension as an argument and appends `.xml` internally.

Compile and run:

```bash
cd PA3
javac *.java
java AetheriaCity AetheriaCity
```

The `output.txt` file can be checked as a reference for sample output.

## PA4 - Launch Operations and Spaceport Transit Planner

PA4 consists of two parts:

- Launch operations timeline: generates schedules from operation dependencies in XML.
- Spaceport transit planner: computes the fastest route using walking and shuttle corridors.

The main entry point is `Main.java`. The program expects two arguments:

1. Launch plan XML file
2. Transit network text input file

Compile:

```bash
cd PA4
javac *.java
```

Run format:

```bash
java Main LaunchPlans.xml <transit_input.txt>
```

This folder contains `LaunchPlans.xml` and `output.txt`. If the second input file for the transit network is not present in the repository, an input file matching the format in the assignment document should be added.

## General Notes

- Each PA folder should be compiled and run independently.
- PDF files contain the assignment specifications.
- Generated `.class` files are not source code and do not need to be committed.
- Sample outputs can be used as references to verify program behavior.
