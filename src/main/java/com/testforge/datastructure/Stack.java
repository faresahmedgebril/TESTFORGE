package com.testforge.datastructure;
import java.util.NoSuchElementException;
public final class Stack<T> {
    private static final class Node<T> { final T value; final Node<T> below; Node(T v,Node<T>b){value=v;below=b;} }
    private Node<T> top; private int size;
    public void push(T value) { top=new Node<>(value,top); size++; }
    public T pop() {
        if(top==null) throw new NoSuchElementException("Stack is empty.");
        T v=top.value; top=top.below; size--; return v;
    }
    public T peek() { if(top==null) throw new NoSuchElementException("Stack is empty."); return top.value; }
    public boolean isEmpty() { return size==0; }
    public int size() { return size; }
}
