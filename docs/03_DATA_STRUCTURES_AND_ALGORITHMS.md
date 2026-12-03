# TestForge — Data Structures and Algorithms

These structures are intentional choices used by real workflows. They complement the relational database; they do not replace it. Persisted records remain the source of truth.

## 1. Required structures

| Structure | TestForge use case | Why it fits | Expected complexity |
|---|---|---|---|
| HashMap<K,V> | In-memory lookup of test cases by ID while preparing a run | Fast repeated lookup during validation | Average O(1) get/put; worst-case O(n) |
| HashSet<K> | Detect duplicate case IDs, requirement links, or imported identifiers | Uniqueness checks without repeated list scans | Average O(1) add/contains |
| ArrayDeque<E> | Process selected test cases in deterministic FIFO order | Efficient add/remove at both ends | O(1) addFirst/addLast/removeFirst |
| PriorityQueue<E> | Triage defects by severity and priority | Retrieve highest-risk defect without sorting the full collection | O(1) peek; O(log n) insert/remove |
| TreeMap<LocalDate, Metric> | Build dashboard metrics by date | Keeps date buckets chronologically sorted | O(log n) put/get |
| Map<RequirementId, Set<TestCaseId>> | Build requirement-to-test-case traceability graph | Find unverified requirements and calculate coverage | O(V + E) full scan |
| LinkedHashMap<K,V> | Render stable status-distribution order | Predictable dashboard display with fast lookup | Average O(1) lookup/insert |

Use Java standard-library implementations, generic types, immutable IDs and explicit comparators. Do not write custom linked lists, trees or hash tables unless the course explicitly requires implementing one from scratch.

## 2. Algorithms to implement and demonstrate

### A. Run preparation and duplicate prevention
1. Load active test cases selected for a run.
2. Insert their IDs into a HashSet<Long>.
3. Reject duplicate IDs before generating executions.
4. Add valid cases to an ArrayDeque<TestCaseRef> in the agreed execution order.
5. Remove from the front as each case is handed to the execution workflow.

**Complexity:** O(n) expected time and O(n) additional memory for n selected cases.

### B. Defect triage ordering

Use a PriorityQueue<DefectSummary> with a deterministic comparator:
1. severity first: CRITICAL, HIGH, MEDIUM, LOW;
2. priority next: HIGHEST, HIGH, MEDIUM, LOW;
3. oldest unresolved defect first as a tie-breaker;
4. defect ID as a final stable tie-breaker.

This is for an in-memory triage view over a bounded page of defects. The database query must still apply authorization, project scope, pagination and filters. Never load every defect in a large project just to sort it in memory.

**Complexity:** O(log n) enqueue/dequeue; O(1) peek.

### C. Requirement traceability and coverage

Build an adjacency map from each requirement ID to the set of test-case IDs that verify it. For a project:
- coveredRequirements = requirements whose adjacency set is not empty;
- uncoveredRequirements = requirements with no linked active test cases;
- requirement coverage = covered requirements / total requirements × 100.

Report uncovered requirements separately; do not count a test case as passing merely because a link exists. Execution pass rate is a different metric.

**Complexity:** O(V + E) to build and scan the graph, where V is requirement/test-case nodes and E is traceability links.

### D. Dashboard time-series aggregation

Aggregate execution outcomes by LocalDate in a TreeMap. The key order guarantees chronological chart output. Keep aggregation pure so it can be unit-tested with fixed data.

**Complexity:** O(n log d) for n execution records and d distinct dates.

## 3. Correctness and edge cases

- Empty collections return zero counts and a defined empty-state response; never divide by zero.
- Duplicate inputs are rejected or de-duplicated according to the operation contract.
- Defect comparators are transitive and deterministic.
- A retest is a new attempt, not an update that erases the original result.
- Requirement coverage excludes deleted/inactive test cases according to the agreed rule.
- Dashboard aggregation uses a consistent timezone (store UTC; convert at the UI boundary).
- Pagination happens before an in-memory priority queue is built.
- Concurrent execution workers must not share a non-thread-safe ArrayDeque; use a concurrent queue only if asynchronous parallel execution is actually implemented.

## 4. Performance test dataset

Prepare a reproducible synthetic dataset containing:
- 100 projects;
- 10,000 requirements;
- 20,000 test cases;
- 60,000 test steps;
- 50,000 test runs;
- 250,000 execution attempts;
- 25,000 defects.

Record environment, database version, seed, query plan and measurement method. If laptop limits require a smaller dataset, state the actual record counts in the report.

## 5. Evidence for the Data Structures assessment

- A class/package diagram showing where each structure is used.
- Unit tests for duplicate detection, queue order, priority order, traceability coverage and date ordering.
- Complexity explanation for each operation.
- Before/after comparison for at least one naïve O(n²) approach improved to expected O(n).
- A note distinguishing in-memory data-structure complexity from database indexes and query plans.


## 6. Implemented domain examples in this branch

| Structure | Implementation | Unit-test evidence |
|---|---|---|
| HashSet + ArrayDeque | RunQueueBuilder validates unique positive case IDs and preserves FIFO order | RunQueueBuilderTest |
| HashMap + HashSet | TraceabilityIndexBuilder builds requirement-to-case adjacency sets and collapses duplicate links | TraceabilityIndexBuilderTest |
| PriorityQueue | DefectTriageQueue retrieves the most severe/highest-priority/oldest defect first | DefectTriageQueueTest |
| TreeMap + EnumMap | ExecutionTrendAggregator returns chronological daily run-case metrics | ExecutionTrendAggregatorTest |
| LinkedHashMap | RunCaseStatusDistribution returns a stable Not Run / Pass / Fail / Blocked order | RunCaseStatusDistributionTest |
| Comparator | DefectTriageOrder guarantees stable ordering, including deterministic tie-breakers | DefectTriageOrderTest |
| Set-based coverage | RequirementCoverageCalculator counts requirements with at least one linked active test case | RequirementCoverageCalculatorTest |

These are pure Java domain utilities. They can be tested without a UI, HTTP server, or database, which keeps algorithm correctness independent of infrastructure.
