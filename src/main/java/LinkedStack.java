/**
 * A simple singly-linked stack implementation with node-based storage.
 * Supports push, pop, peek, isEmpty, size operations in O(1).
 */
public class LinkedStack<T> {
    private static class Node<E> {
        E val;
        Node<E> next;
        Node(E v, Node<E> n) { this.val = v; this.next = n; }
    }

    private Node<T> top;
    private int size;

    public void push(T item) {
        top = new Node<>(item, top);
        size++;
    }

    public T pop() {
        if (top == null) return null;
        T v = top.val;
        top = top.next;
        size--;
        return v;
    }

    public T peek() {
        return top == null ? null : top.val;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }
}
