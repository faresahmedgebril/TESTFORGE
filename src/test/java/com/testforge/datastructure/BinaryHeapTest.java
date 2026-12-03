package com.testforge.datastructure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BinaryHeapTest {
    @Test void returnsValuesInPriorityOrder(){
        BinaryHeap<Integer> heap=new BinaryHeap<>(Integer::compare);
        heap.offer(7);heap.offer(2);heap.offer(9);heap.offer(1);heap.offer(2);
        assertEquals(1,heap.poll());assertEquals(2,heap.poll());assertEquals(2,heap.poll());
        assertEquals(7,heap.poll());assertEquals(9,heap.poll());assertTrue(heap.isEmpty());
    }
    @Test void peekDoesNotRemoveAndSizeTracks(){
        BinaryHeap<String> heap=new BinaryHeap<>(String::compareTo);
        heap.offer("b");heap.offer("a");assertEquals("a",heap.peek());assertEquals(2,heap.size());
    }
    @Test void rejectsNullComparatorValueAndEmptyPoll(){
        assertThrows(NullPointerException.class,()->new BinaryHeap<Integer>(null));
        BinaryHeap<Integer> heap=new BinaryHeap<>(Integer::compare);
        assertThrows(NullPointerException.class,()->heap.offer(null));
        assertThrows(java.util.NoSuchElementException.class,heap::poll);
    }
}
