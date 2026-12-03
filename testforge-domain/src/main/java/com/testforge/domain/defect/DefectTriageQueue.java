package com.testforge.domain.defect;

import java.util.PriorityQueue;

public final class DefectTriageQueue {

    private final PriorityQueue<DefectSummary> queue =
            new PriorityQueue<>(DefectTriageOrder.COMPARATOR);

    public void offer(DefectSummary defect) {
        if (defect == null) {
            throw new IllegalArgumentException("defect is required");
        }
        queue.offer(defect);
    }

    public DefectSummary peek() {
        return queue.peek();
    }

    public DefectSummary poll() {
        return queue.poll();
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
