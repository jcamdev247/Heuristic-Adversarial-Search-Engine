# Heuristic Adversarial Search Engine (Java / Swing)

### Strategic Decision Support System using Weighted Scoring & Pattern Recognition

## 1. Executive Summary
This project implements a **Heuristic Search Algorithm** designed to solve adversarial zero-sum problems (Pente). Unlike naive brute-force implementations, this engine utilizes a **Priority-Based Decision Tree** to evaluate board states in real-time. It demonstrates the application of **Resource Optimization**, **State Management**, and **Object-Oriented Architecture** in a constrained environment.

**Primary Capabilities:**
* **Adversarial Threat Detection:** Identifies and blocks opponent victory conditions ("Open Threes/Fours") using sliding-window analysis.
* **State Persistence:** Implements `Stack<int[][]>` data structures to manage history states, enabling O(1) rollback (Undo/Redo) without recursion overhead.
* **Algorithmic Efficiency:** Utilizes **Labeled Loops** (`directionLoop`, `lineLoop`) to prune search space and reduce CPU cycles during matrix traversal.

---

## 2. Technical Architecture

### A. The Heuristic Scoring Engine (`AllAIMoves.java`)
The core logic resides in a priority-based evaluation system. The AI does not guess; it calculates a "Threat Score" for every possible move based on a weighted matrix:

| Pattern Detected | Threat Score | Strategic Implication |
| :--- | :--- | :--- |
| **Win Condition (5-in-row)** | `15` | Critical Opportunity (Execute Immediately) |
| **Defensive Block (Opponent 4)** | `15` | Critical Risk (Must Block) |
| **Capture Threat (2-in-row)** | `12` | Resource Acquisition |
| **Strategic Build (Open 3)** | `11` | Growth Strategy |

**Code Highlight: Optimization Strategy**
To prevent $O(n^2)$ performance degradation during board scanning, the engine uses **labeled breaks** to exit nested loops immediately upon finding a higher-priority move, effectively "pruning" the remaining search logic for that node.

```java
// Source: AllAIMoves.java
directionLoop:
for (Direction direction : allDirections) {
    // ... logic ...
    if (stone[newRow][newCol] == -stone[row][column]) {
        break directionLoop; // Optimization: Immediate exit on invalid path
    }
}
