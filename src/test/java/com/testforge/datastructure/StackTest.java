package com.testforge.datastructure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StackTest {
    @Test void followsLastInFirstOut(){
        Stack<Integer> stack=new Stack<>();stack.push(1);stack.push(2);stack.push(3);
        assertEquals(3,stack.peek());assertEquals(3,stack.pop());assertEquals(2,stack.pop());
        assertEquals(1,stack.pop());assertTrue(stack.isEmpty());
    }
    @Test void reportsSizeAfterOperations(){
        Stack<String> stack=new Stack<>();assertEquals(0,stack.size());
        stack.push("edit");assertEquals(1,stack.size());stack.pop();assertEquals(0,stack.size());
    }
    @Test void rejectsEmptyPopAndPeek(){
        Stack<Integer> stack=new Stack<>();
        assertThrows(java.util.NoSuchElementException.class,stack::pop);
        assertThrows(java.util.NoSuchElementException.class,stack::peek);
    }
}
