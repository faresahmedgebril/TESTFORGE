# Data Structures and Algorithms Design

## 1. Design principle

Every custom data structure must solve a real TestForge problem and have unit tests for its invariants and complexity-sensitive behavior. Do not replace every Java Collection with a custom implementation. Use the JDK collections where they are the clearest production choice; isolate custom educational implementations in testforge-datastructures.

## 2. Required structures

| Structure | TestForge use case | Key operations | Expected complexity |
|---|---|---|---|
| Hash table | Fast lookup of requirements, cases, and defects by human-readable key | put, get, remove, containsKey, resize | Average O(1); worst O(n) |
| Directed graph (adjacency list) | Requirement → design → test case → execution → defect traceability and impact analysis | addVertex, addEdge, BFS, DFS, impactedNodes | BFS/DFS O(V + E) |
| Binary heap / priority queue | Risk-based selection of the next test execution | offer, peek, poll, updatePriority | Peek O(1); offer/poll O(log n) |
| Stack | Undo/redo of unsaved test-step editor commands in the desktop client | push, pop, peek, isEmpty | O(1) |
| Doubly linked list | In-memory navigation through a large chronological execution-history view | addFirst, addLast, remove, iterate | O(1) at known node; traversal O(n) |

## 3. Traceability graph

Represent each artifact as a typed node:
- RequirementNode
- DesignArtifactNode
- TestCaseNode
- ExecutionNode
- DefectNode

Edges are typed relationships such as REFINED_BY, VERIFIED_BY, EXECUTED_AS, and REPORTED_AS. The graph must reject duplicate edges and validate that source/target project IDs match. Persisted truth remains in the relational database; the graph is a query/analysis structure built from repository data.

### Example impact analysis

If requirement REQ-LOGIN-02 changes:
1. Locate the requirement node through the hash index.
2. Traverse outgoing graph edges using BFS.
3. Return downstream design artifacts, test cases, executions, and defects.
4. Flag test cases for review and show the affected test cycles.
5. Never automatically mark an execution as Pass or modify historical evidence.

## 4. Risk-based test priority

Use a max-heap where each queued test item has a calculated risk score. A transparent initial formula is:

Risk Score = Requirement Impact Weight × Failure Likelihood Weight × Change Exposure Weight

Each factor uses a documented scale, for example 1–5. The score is a scheduling aid, not a replacement for QA judgment. Equal scores use insertion sequence as a stable tie-breaker. The queue must support stale-entry detection or explicit priority update rules.

## 5. Hash table requirements

Implement a generic hash table with:
- Collision handling (separate chaining is recommended for the first implementation).
- Load-factor threshold and resize/rehash.
- Correct behavior for null policy, equal keys, and hash collisions.
- Removal without breaking a collision chain.
- Tests using deliberately colliding keys and large insert/remove sequences.

## 6. Graph requirements

Implement a directed adjacency-list graph with:
- Vertices and typed edges.
- BFS and DFS traversal.
- Reachability/impact analysis.
- Duplicate-edge handling.
- Cycle detection where the relationship type requires a DAG.
- Tests for disconnected vertices, cycles, duplicate edges, empty graph, and large graph traversal.

## 7. Heap requirements

Implement a generic binary heap with a comparator:
- Parent index = (i - 1) / 2.
- Left child = 2i + 1.
- Right child = 2i + 2.
- Maintain the heap invariant after insertion and removal.
- Test ascending/descending comparators, duplicate priorities, empty-queue behavior, and deterministic tie-breaking.

## 8. Stack and linked-list requirements

- Stack commands affect unsaved editor state only; they must never erase a persisted execution or audit record.
- The linked list is an in-memory presentation/navigation structure. The database remains the source of truth.
- Test empty, single-item, and repeated insert/remove behavior.

## 9. Performance evidence

For each custom structure, document test inputs and compare it with the closest JDK collection on representative sizes (for example 100, 1,000, and 10,000 items). Record measured results; do not claim complexity based on timing alone. Correctness and invariants are release gates.