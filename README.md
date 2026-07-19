# Hybrid MFF-GA-VMCA

## Hybrid Modified First-Fit Genetic Algorithm-Based VM Clustering Approach for Energy-Efficient VM Placement in Sustainable Cloud Data Centers

---

## Overview

This repository contains the complete implementation of the proposed **Hybrid MFF-GA-VMCA**, developed for energy-efficient Virtual Machine (VM) placement in cloud data centers.

The proposed framework combines:

- Modified First-Fit VM Clustering Algorithm (MFF-VMCA)
- Genetic Algorithm-based VM Clustering Approach (GA-VMCA)

to achieve

- Energy-efficient VM placement
- Communication-aware clustering
- SLA-aware scheduling
- Reduced active hosts
- Lower execution overhead
- Improved resource utilization

The implementation is based on **CloudSim 5.0**.

---

# Repository Structure

```
Hybrid-MFF-GA-VMCA
│
├── README.md
├── LICENSE
├── CITATION.cff
├── pom.xml
│
├── cloudsim
│
│   └── src
│
│       └── org
│
│           └── cloudbus
│
│               └── cloudsim
│
│                   └── hybridvmca
│
│                       ├── allocation
│                       │
│                       │    MFFVMCAAllocationPolicy.java
│                       │
│                       │    GAVMCAAllocationPolicy.java
│                       │
│                       │    HybridMFFGAVMCAAllocationPolicy.java
│                       │
│                       ├── clustering
│                       │
│                       │    VMCluster.java
│                       │
│                       │    CommunicationMatrix.java
│                       │
│                       ├── workload
│                       │
│                       │    WorkloadPredictor.java
│                       │
│                       ├── ga
│                       │
│                       │    Chromosome.java
│                       │
│                       │    Population.java
│                       │
│                       │    FitnessFunction.java
│                       │
│                       │    Selection.java
│                       │
│                       │    Crossover.java
│                       │
│                       │    Mutation.java
│                       │
│                       ├── util
│                       │
│                       │    CSVExporter.java
│                       │
│                       │    Statistics.java
│                       │
│                       └── Main.java
│
├── datasets
│
├── results
│
├── python
│
└── latex
```

---

# Algorithms

The repository contains three VM placement algorithms.

---

## Algorithm 1

### Modified First-Fit VM Clustering Algorithm (MFF-VMCA)

Purpose

- Communication-aware VM clustering
- Fast heuristic placement
- Low computational overhead

Characteristics

- Heuristic
- Deterministic
- Energy-aware
- Resource-aware

Time Complexity

```
O(N² + NM)
```

where

N = Number of VMs

M = Number of Hosts

---

## Algorithm 2

### Genetic Algorithm VM Clustering Approach (GA-VMCA)

Purpose

- Global optimization
- Multi-objective VM placement
- Minimize energy
- Reduce SLA violation

Characteristics

- Evolutionary algorithm
- Population-based search
- Multi-objective optimization

Time Complexity

```
O(G × P × N)
```

where

G = Number of generations

P = Population size

N = Number of VMs

---

## Algorithm 3

### Hybrid MFF-GA-VMCA

Purpose

Combine

- Fast convergence of MFF

with

- Global optimization capability of GA

Hybrid Workflow

```
Incoming VM Requests
        │
        ▼
Workload Prediction
        │
        ▼
Communication Analysis
        │
        ▼
VM Clustering
        │
        ▼
MFF Initial Placement
        │
        ▼
Chromosome Encoding
        │
        ▼
GA Optimization
        │
        ▼
Repair Operator
        │
        ▼
Optimized VM Placement
```

Complexity

```
O(N² + NM + GPN)
```

---

# Project Workflow

```
VM Requests

↓

Workload Predictor

↓

Communication Matrix

↓

VM Clustering

↓

MFF Initial Placement

↓

GA Initialization

↓

Fitness Evaluation

↓

Selection

↓

Crossover

↓

Mutation

↓

Repair Operator

↓

Best Chromosome

↓

VM Allocation

↓

Results Generation
```

---

# Where to Place the Algorithms

## MFF Algorithm

```
cloudsim/src/org/cloudbus/cloudsim/hybridvmca/allocation/

MFFVMCAAllocationPolicy.java
```

---

## GA Algorithm

```
cloudsim/src/org/cloudbus/cloudsim/hybridvmca/allocation/

GAVMCAAllocationPolicy.java
```

---

## Hybrid Algorithm

```
cloudsim/src/org/cloudbus/cloudsim/hybridvmca/allocation/

HybridMFFGAVMCAAllocationPolicy.java
```

---

# Supporting Classes

The allocation policies depend on the following classes.

```
VMCluster.java

CommunicationMatrix.java

WorkloadPredictor.java

Chromosome.java

Population.java

FitnessFunction.java

Selection.java

Mutation.java

Crossover.java

RepairOperator.java

CSVExporter.java

Statistics.java
```

---

# Fitness Function

The optimization objective is

```
Fitness(X)

=

1

----------------------------------------

αE + βSLA + γC + δH + λP
```

where

E

Energy Consumption

SLA

SLA Violations

C

Communication Cost

H

Active Hosts

P

Penalty Function

Recommended weights

```
α = 0.40

β = 0.25

γ = 0.20

δ = 0.10

λ = 0.05
```

---

# GA Parameters

Population Size

```
50
```

Maximum Generations

```
100
```

Tournament Size

```
3
```

Crossover Probability

```
0.80
```

Mutation Probability

```
0.05
```

Elitism

```
10%
```

Stopping Criteria

```
100 generations

OR

No improvement in fitness
```

---

# Experimental Configuration

Simulator

```
CloudSim 5.0
```

Programming Language

```
Java 17
```

IDE

```
Eclipse

or

IntelliJ IDEA
```

Operating System

```
Windows 11

Ubuntu 22.04

macOS
```

---

# Performance Metrics

The following metrics are evaluated.

- Energy Consumption

- SLA Violation

- Resource Utilization

- Active Hosts

- Execution Time

- Bandwidth Consumption

- Communication Cost

---

# Statistical Analysis

The implementation includes

- Mean

- Standard Deviation

- Paired t-test

- Wilcoxon Signed Rank Test

- 95% Confidence Interval

- 5-fold Cross Validation

- 30 Independent Simulation Runs

---

# Expected Outputs

The simulation generates

```
Energy.csv

SLA.csv

ExecutionTime.csv

Bandwidth.csv

Utilization.csv

ActiveHosts.csv
```

Graphs

```
Energy Comparison

SLA Comparison

Utilization Comparison

Execution Time

Bandwidth

Ablation Study

Statistical Analysis
```

---

# Compilation

Compile

```
mvn clean install
```

or

```
javac Main.java
```

---

# Execution

Run

```
java Main
```

Results are automatically stored inside

```
results/
```

---

# Future Work

Future extensions include

- Deep Reinforcement Learning

- Multi-objective NSGA-II

- Container Placement

- Edge Computing

- Kubernetes Integration

- Federated Cloud Scheduling

---

# Citation

If you use this repository, please cite

```
@article{HybridMFFGAVMCA2026,

title={Hybrid Modified First-Fit Genetic Algorithm-Based VM Clustering Approach for Energy-Efficient VM Placement in Sustainable Cloud Data Centers},

author={Your Name},

journal={Under Review},

year={2026}

}
```

---

# License

MIT License

---

# Contact

For questions regarding the implementation, algorithms, or experimental setup, please open an issue in this repository or contact the corresponding author.

---

© 2026 Hybrid MFF-GA-VMCA Research Project