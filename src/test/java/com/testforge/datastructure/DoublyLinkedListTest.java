package com.testforge.datastructure;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DoublyLinkedListTest {
    @Test void addsAndTraversesInOrder(){
        DoublyLinkedList<Integer> list=new DoublyLinkedList<>();
        list.addFirst(2);list.addFirst(1);list.addLast(3);
        assertEquals(3,list.size());assertEquals(List.of(1,2,3),toList(list));
        assertEquals(1,list.get(0));assertEquals(3,list.get(2));
    }
    @Test void removesHeadMiddleAndTail(){
        DoublyLinkedList<String> list=new DoublyLinkedList<>();
        list.addLast("a");list.addLast("b");list.addLast("c");
        assertEquals("a",list.removeFirst());assertEquals("c",list.removeLast());
        assertEquals("b",list.removeAt(0));assertTrue(list.isEmpty());
    }
    @Test void rejectsInvalidIndexesAndEmptyRemoval(){
        DoublyLinkedList<Integer> list=new DoublyLinkedList<>();
        assertThrows(IndexOutOfBoundsException.class,()->list.get(0));
        assertThrows(IndexOutOfBoundsException.class,()->list.removeAt(-1));
        assertThrows(java.util.NoSuchElementException.class,list::removeLast);
    }
    private static <T> List<T> toList(Iterable<T> values){
        java.util.ArrayList<T> out=new java.util.ArrayList<>();values.forEach(out::add);return out;
    }
}
