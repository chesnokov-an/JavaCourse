package org.example.chapter10.task19;

public class Stack {
    class Node {
        Object value;
        Node next;
    }

    private Node top;

    public void push(Object value) {
        Node node = new Node();
        node.value = value;
        node.next = top;
        top = node;
    }

    public Object pop() {
        if (top == null) {
            return null;
        }
        Node node = top;
        top = node.next;
        return node.value;
    }

    public int size() {
        int count = 0;
        for (Node node = top; node != null; node = node.next) {
            count++;
        }
        return count;
    }
}
