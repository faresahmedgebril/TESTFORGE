package com.testforge.datastructure;
import java.util.Iterator;
import java.util.NoSuchElementException;

public final class DoublyLinkedList<T> implements Iterable<T> {
    private static final class Node<T> {
        final T value; Node<T> previous,next;
        Node(T value) { this.value=value; }
    }
    private Node<T> head,tail;
    private int size;
    public void addFirst(T value) {
        Node<T> n=new Node<>(value);
        if (head==null) head=tail=n;
        else { n.next=head; head.previous=n; head=n; }
        size++;
    }
    public void addLast(T value) {
        Node<T> n=new Node<>(value);
        if (tail==null) head=tail=n;
        else { n.previous=tail; tail.next=n; tail=n; }
        size++;
    }
    public T get(int index) { return nodeAt(index).value; }
    public T removeAt(int index) {
        Node<T> n=nodeAt(index);
        if (n.previous==null) head=n.next; else n.previous.next=n.next;
        if (n.next==null) tail=n.previous; else n.next.previous=n.previous;
        size--; return n.value;
    }
    public T removeFirst() {
        if (isEmpty()) throw new NoSuchElementException("List is empty.");
        return removeAt(0);
    }
    public T removeLast() {
        if (isEmpty()) throw new NoSuchElementException("List is empty.");
        return removeAt(size-1);
    }
    public int size() { return size; }
    public boolean isEmpty() { return size==0; }
    private Node<T> nodeAt(int index) {
        if (index<0 || index>=size) throw new IndexOutOfBoundsException(index);
        if (index<size/2) {
            Node<T> n=head; for(int i=0;i<index;i++) n=n.next; return n;
        }
        Node<T> n=tail; for(int i=size-1;i>index;i--) n=n.previous; return n;
    }
    @Override public Iterator<T> iterator() {
        return new Iterator<>() {
            Node<T> current=head;
            public boolean hasNext() { return current!=null; }
            public T next() {
                if(current==null) throw new NoSuchElementException();
                T value=current.value; current=current.next; return value;
            }
        };
    }
}
