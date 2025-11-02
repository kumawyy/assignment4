# Assignment 4 

## 1. Project Overview

This project implements a scheduling model for a **Smart City / Smart Campus** environment.  
The system models interdependent tasks (such as street cleaning, maintenance, and sensor calibration) as a **directed weighted graph**,  
where each node represents a task and each edge represents a dependency or prerequisite relationship between tasks.

The main objectives are:

1. Detect **Strongly Connected Components (SCCs)** to identify and group cyclic dependencies.
2. Build a **condensed Directed Acyclic Graph (DAG)** where each SCC becomes a single node.
3. Compute **topological order** of task groups to determine feasible execution order.
4. Calculate **shortest and longest paths** to identify both optimal and critical execution sequences.

---

## 2. Algorithms Implemented

### 2.1 Strongly Connected Components (SCC)

**Algorithm:** Tarjan’s Algorithm  
**Complexity:** O(V + E)

Tarjan’s algorithm uses depth-first search to discover all vertices that form cycles (i.e., mutually reachable vertices).  
All vertices in one SCC are grouped and collapsed into a single node in the resulting condensed DAG.

**Example:**
```
Input: data/large1.json
Output:
SCCs: [[0], [1], [2,3,4,5,6,7,8,9,10,11,12], [13], ...]
Sizes: [1, 1, 11, 1, 1, ...]
Condensed graph saved to: data/large1.json.condensed.json
```

---

### 2.2 Topological Ordering

**Algorithm:** Kahn’s Algorithm  
**Complexity:** O(V + E)

After SCC compression, the resulting DAG is acyclic.  
Kahn’s algorithm computes a topological order of nodes so that every directed edge (u → v) appears with `u` before `v`.  
This represents a valid order for task execution.

**Example:**
```
Topo order: [17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0]
```

---

### 2.3 Shortest Paths in DAG

**Algorithm:** Dynamic Programming (DP) on Topological Order  
**Complexity:** O(V + E)

The algorithm processes nodes in topological order and performs relaxation on all outgoing edges.  
It computes minimal cost or duration from a given **source vertex** to all reachable nodes.

**Example:**
```
Source: 17
dist[0]=23.00 path=[17, 15, 12, 7, 2, 1, 0]
dist[15]=3.00 path=[17, 15]
Metrics: relaxations=21 timeMs=0
```

---

### 2.4 Longest Paths in DAG

**Algorithm:** Modified DP for Longest Paths**  
**Complexity:** O(V + E)

This algorithm is similar to the shortest path but reverses relaxation to maximize path weights.  
It identifies the **critical path** — the sequence of dependent tasks that defines total completion time.

**Example:**
```
Best sink=0 length=65.00 path=[17, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0]
```

---

## 3. Input and Output Format

### Input format (`.json`)
```json
{
  "directed": true,
  "n": 12,
  "weight_model": "edge",
  "source": 0,
  "edges": [[0,1,2], [1,2,3], [2,3,1]]
}
```

### Condensed format (`.condensed.json`)
```json
{
  "directed": true,
  "n": 6,
  "edges": [[0,1,2], [1,2,5], [2,3,1]],
  "source": 1,
  "components": [[0,1,2], [3], [4], [5,6]]
}
```

Each original graph produces a `*.condensed.json` file representing the DAG formed by SCC compression.

---

## 4. Running Instructions

### Build the project
```
mvn clean package
```

### Run algorithms for all datasets
```
for f in data/*.json; do
  echo "===== Processing $f ====="
  java -jar target/assignment4-scc-dag-1.0.0-jar-with-dependencies.jar scc --algo tarjan "$f"
  java -jar target/assignment4-scc-dag-1.0.0-jar-with-dependencies.jar topo "$f.condensed.json"
  java -jar target/assignment4-scc-dag-1.0.0-jar-with-dependencies.jar shortest "$f.condensed.json"
  java -jar target/assignment4-scc-dag-1.0.0-jar-with-dependencies.jar longest "$f.condensed.json"
  echo ""
done
```

All results are printed to the terminal and saved in the `data/` directory.

---

## 5. Experimental Results

| Dataset | Vertices | Edges | SCC Count | Topo Length | Shortest Path Length | Longest Path Length |
|----------|-----------|--------|-------------|---------------|----------------------|---------------------|
| small1.json | 8 | 8 | 6 | 6 | 10 | 10 |
| small2.json | 7 | 6 | 7 | 7 | 6 | 6 |
| small3.json | 9 | 9 | 7 | 7 | 6 | 6 |
| medium1.json | 14 | 14 | 12 | 12 | 14 | 14 |
| medium2.json | 16 | 16 | 14 | 14 | 13 | 13 |
| medium3.json | 15 | 14 | 11 | 11 | 8 | 8 |
| large1.json | 28 | 34 | 18 | 18 | 65 | 65 |
| large2.json | 30 | 34 | 20 | 20 | 55 | 55 |
| large3.json | 32 | 37 | 1 | 1 | 0 | 0 |

All datasets were processed successfully.  
Execution time remained constant (`timeMs=0`) due to the linear nature of the algorithms.

---

## 6. Analysis and Observations

1. **Cycle Detection:**  
   The SCC stage correctly identified cyclic dependencies and grouped them into components.  
   For example, `large3.json` consisted of one giant SCC, while smaller graphs contained several small cycles.

2. **Condensed DAG:**  
   Each `*.condensed.json` file represented a valid acyclic structure with reduced complexity and fewer nodes.  
   This step ensures that subsequent algorithms (topological sort, shortest/longest paths) operate correctly.

3. **Topological Order:**  
   The computed orders correctly followed dependency direction, ensuring consistent task scheduling.

4. **Path Analysis:**
    - **Shortest paths** identified minimal time/cost sequences for execution.
    - **Longest paths** represented critical chains of tasks limiting overall completion time.

5. **Performance:**  
   All operations (SCC, TopoSort, DP) demonstrated linear runtime O(V + E).  
   Even large graphs (30+ vertices) executed instantly, confirming scalability.

---

## 7. File Structure

```
assignment4/
├── pom.xml
├── src/
│   ├── main/java/
│   │   ├── scc/           → Tarjan SCC implementation
│   │   ├── topo/          → Kahn topological sort
│   │   ├── dag/           → Shortest and longest path algorithms
│   │   ├── graphgen/      → Graph generator utility
│   │   └── cli/           → Command-line interface
│   └── test/java/tests/   → Unit tests
├── data/
│   ├── small1.json
│   ├── small2.json
│   ├── small3.json
│   ├── medium1.json
│   ├── medium2.json
│   ├── medium3.json
│   ├── large1.json
│   ├── large2.json
│   ├── large3.json
│   └── *.condensed.json
└── target/
    └── assignment4-scc-dag-1.0.0-jar-with-dependencies.jar
```

---

## 8. Conclusion

This project demonstrates the integration of multiple graph algorithms to handle task scheduling problems efficiently.  
By applying SCC compression, the system removes cyclic dependencies and produces a clean DAG suitable for analysis.  
Topological sorting defines execution order, while shortest and longest path algorithms identify optimal and critical sequences.

The final system achieves:
- Accurate detection of cyclic dependencies,
- Efficient linear-time performance,
- Reusable modular code for large-scale scheduling problems.
