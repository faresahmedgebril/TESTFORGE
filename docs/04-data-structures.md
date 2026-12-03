# 04 — Data Structures and Algorithms

## 1. Rule

A custom data structure must solve a real in-memory problem in TESTFORGE. It must not be added only to satisfy a course checklist, and it must not replace relational persistence or MySQL indexes.

## 2. Required structures

| Structure | TESTFORGE use | Required operations | Target complexity |
|---|---|---|---|
| DoublyLinkedList<T> | Ordered test steps in the test-case editor; previous/next navigation and step reordering | add/remove at ends, insert/remove at index, get, forward/backward iteration | O(1) ends; O(n) indexed access/search |
| CircularQueue<T> | FIFO batch test execution scheduler | enqueue, dequeue, peek, isEmpty, size | O(1) enqueue/dequeue |
| Stack<T> | Undo history for unsaved test-step editing commands | push, pop, peek, isEmpty | O(1) |
| HashTable<K,V> | Fast in-memory lookup of test-case metadata within an execution batch | put, get, remove, containsKey, resize | Average O(1), worst O(n) |
| BinaryHeap<T> / PriorityQueue<T> | Risk/priority-first selection of execution items | offer, peek, poll | O(log n) insertion/removal; O(1) peek |

## 3. Integration contracts

- Test-step editor uses a list interface and should not know the linked-list node implementation.
- Execution service accepts a queue/scheduler interface; implementations can be unit-tested without a database.
- Undo operates on reversible commands, not raw UI controls.
- Batch lookup cache is scoped to one run and is discarded after execution.
- Priority rules are deterministic and documented (risk score, then priority, then stable ID).

## 4. Generic implementation rules

- Use Java generics and avoid raw types.
- Define null and duplicate-key policies explicitly.
- Maintain head/tail/size invariants.
- Handle empty, single-element and capacity-boundary cases.
- Provide iterator behavior where it makes sense.
- Do not expose internal nodes or mutable backing arrays.
- Document expected and worst-case time/space complexity.
- Prefer composition and interfaces; avoid inheritance-heavy designs.

## 5. Testing rules

For every structure, cover:
- Empty structure operations.
- One element and multiple elements.
- Duplicate values/keys.
- Remove first, middle and last where applicable.
- Resize or wrap-around conditions where applicable.
- Null handling and invalid index/capacity behavior.
- Invariant checks after randomized operation sequences.

## 6. Performance evidence

Compare custom structures with the relevant Java Collections implementation using the same data volume and operation mix. Report environment, input sizes, warm-up method, repetitions and observed results. Do not claim a custom implementation is faster based on one unrepeatable run.

## 7. Scope guard

At least three structures must be integrated into real workflows for the MVP. The full set of five should be implemented and tested if time permits. Database indexes remain the responsibility of MySQL.
