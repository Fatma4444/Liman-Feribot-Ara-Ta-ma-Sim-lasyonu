package org.example;

public class Stack<T> {
    private Node<T> top;
    private int size = 0, limit;

    public Stack(int limit) { this.limit = limit; }

    public void push(T item) {
        if (size >= limit) return;
        Node<T> newNode = new Node<>(item);
        newNode.next = top;
        top = newNode;
        size++;
    }

    public T pop() {
        if (top == null) return null;
        T data = top.data;
        top = top.next;
        size--;
        return data;
    }

    public T peek() {
        return (top != null) ? top.data : null;
    }

    public int size() { return size; }
    public boolean isEmpty() { return top == null; }
    public boolean isFull() { return size >= limit; }
}
