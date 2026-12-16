# 04 — Data Structures and Algorithms

Each custom structure has a focused in-memory responsibility. None replaces SQLite tables, foreign keys or database indexes.

| Structure | TESTFORGE responsibility | Main operations | Expected complexity |
|---|---|---|---|
| DoublyLinkedList<T> | Holds an ordered draft of test-step actions while creating a test case. | addFirst, addLast, get, removeAt, removeFirst, removeLast, iterate | O(1) at ends; O(n) indexed access |
| CircularQueue<T> | Maintains FIFO order for scheduled test cases before adding them to a run. | enqueue, dequeue, peek, size, isEmpty | O(1) amortized enqueue/dequeue |
| Stack<T> | LIFO primitive for future undo history of test-step editing; current MVP validates it independently. | push, pop, peek, size, isEmpty | O(1) |
| HashTable<K,V> | Indexes selected test cases by ID during run scheduling. | put, get, remove, containsKey | Average O(1), worst O(n) |
| BinaryHeap<T> | Selects higher-priority test cases before inserting the scheduled cases into the FIFO queue. | offer, peek, poll | O(log n) offer/poll; O(1) peek |

## Implementation rules
- Use Java generics; avoid raw types.
- Define null and duplicate policies.
- Maintain head/tail/size and heap-order invariants.
- Do not expose internal nodes or backing arrays.
- Handle empty, one-element, wraparound, resize and collision cases.
- Keep priority ordering deterministic: CRITICAL → HIGH → MEDIUM → LOW, then ascending test-case ID.

## Test coverage
JUnit covers:
- Empty and single-element behavior.
- Add/remove from each relevant end.
- FIFO and LIFO ordering.
- Queue wraparound and resizing.
- Hash collisions, update, remove and resizing.
- Heap priority and duplicate priorities.
- Null and invalid inputs.

Performance claims require repeatable measurements against the relevant Java Collections implementation with environment, input size, warm-up and operation mix documented.
