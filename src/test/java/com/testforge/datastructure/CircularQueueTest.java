package com.testforge.datastructure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CircularQueueTest {
    @Test void maintainsFifoOrderAcrossWrapAndResize(){
        CircularQueue<Integer> q=new CircularQueue<>(2);
        q.enqueue(1);q.enqueue(2);assertEquals(1,q.dequeue());
        q.enqueue(3);q.enqueue(4);
        assertEquals(2,q.dequeue());assertEquals(3,q.dequeue());assertEquals(4,q.dequeue());
        assertTrue(q.isEmpty());
    }
    @Test void peekDoesNotRemove(){
        CircularQueue<String> q=new CircularQueue<>();q.enqueue("first");
        assertEquals("first",q.peek());assertEquals(1,q.size());
    }
    @Test void rejectsInvalidCapacityAndEmptyRead(){
        assertThrows(IllegalArgumentException.class,()->new CircularQueue<>(0));
        CircularQueue<Integer> q=new CircularQueue<>();
        assertThrows(java.util.NoSuchElementException.class,q::dequeue);
        assertThrows(java.util.NoSuchElementException.class,q::peek);
    }
}
