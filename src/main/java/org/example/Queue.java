package org.example;

public class Queue<T> {
    private Node<T> head, tail;
    private int count = 0;

    public void enqueue(T item) {
        Node<T> newNode = new Node<>(item);
        if (tail == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        count++;
    }

    public T dequeue() {
        if (head == null) return null;
        T data = head.data;
        head = head.next;
        if (head == null) tail = null;
        count--;
        return data;
    }

    public T peek() {
        return (head != null) ? head.data : null;
    }

    public boolean isEmpty() { return count == 0; }
    public int size() { return count; }
}