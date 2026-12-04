package org.example.chapter10.task20;

public class Queue {
    class Node {
        Object value;
        Node next;
    }

    private Node head;
    private Node tail;

    public void add(Object value) {
        Node node = new Node();
        if (head == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        tail.value = value;
    }

    public Object remove() {
        if (head == null) {
            return null;
        }
        Node node = head;
        head = node.next;
        return node.value;
    }

    static void main() {
        Queue queue = new Queue();
        queue.add("один");
        queue.add("два");
        queue.add("три");

        System.out.println(queue.remove());
        System.out.println(queue.remove());
        System.out.println(queue.remove());
        System.out.println(queue.remove());
        System.out.println("В одном потоке работает, но от гонок не защищена.");
    }
}
