/**
 * A simple singly-linked queue implementation with node-based storage.
 * Supports offer, poll, peek, isEmpty, size in O(1).
 */
public class LinkedQueue<T> {
    private static class Node<E> {
        E val;
        Node<E> next;
        Node(E v) { this.val = v; }
    }

    private Node<T> head; // front
    private Node<T> tail; // back
    private int size;

    public void offer(T item) {
        Node<T> n = new Node<>(item);
        if (tail == null) {
            head = tail = n;
        } else {
            tail.next = n;
            tail = n;
        }
        size++;
    }

    public void add(T item) { // alias for offer
        offer(item);
    }

    public T poll() {
        if (head == null) return null;
        T v = head.val;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return v;
    }

    public T peek() {
        return head == null ? null : head.val;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() { return size; }

    public void clear() {
        head = tail = null;
        size = 0;
    }
}
