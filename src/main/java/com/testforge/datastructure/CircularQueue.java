package com.testforge.datastructure;
import java.util.NoSuchElementException;

public final class CircularQueue<T> {
    private Object[] items; private int head,tail,size;
    public CircularQueue() { this(8); }
    public CircularQueue(int capacity) {
        if(capacity<1) throw new IllegalArgumentException("Capacity must be positive.");
        items=new Object[capacity];
    }
    public void enqueue(T value) {
        if(size==items.length) resize(items.length*2);
        items[tail]=value; tail=(tail+1)%items.length; size++;
    }
    @SuppressWarnings("unchecked") public T dequeue() {
        if(isEmpty()) throw new NoSuchElementException("Queue is empty.");
        T value=(T)items[head]; items[head]=null; head=(head+1)%items.length; size--;
        if(size==0) tail=head; return value;
    }
    @SuppressWarnings("unchecked") public T peek() {
        if(isEmpty()) throw new NoSuchElementException("Queue is empty.");
        return (T)items[head];
    }
    public boolean isEmpty() { return size==0; }
    public int size() { return size; }
    private void resize(int cap) {
        Object[] next=new Object[cap];
        for(int i=0;i<size;i++) next[i]=items[(head+i)%items.length];
        items=next; head=0; tail=size;
    }
}
