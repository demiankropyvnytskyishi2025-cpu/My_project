package com.my.project;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class Linked_List <T extends Comparable<T>> implements Iterable<T> {
    private final Node <T> root = new Node<>();

    private static class Node <T> {
        T val;
        Node<T> nxt = null;
        public Node(T val) { this.val = val; }
        public Node() {}
    }
    public List<String> toIndexedStrings() {
        List<String> result = new ArrayList<>();
        Node<T> curr = root.nxt;
        int count = 0;
        while (curr != null) {
            result.add("Index " + count + " = " + curr.val);
            count++;
            curr = curr.nxt;
        }
        return result;
    }
    public void add(T t) {
        Node<T> curr = root;
        while (curr.nxt != null) {
            curr = curr.nxt;
        }
        curr.nxt = new Node<>(t);
    }

    public int size() {
        int count = 0;
        Node<T> current = root.nxt;
        while (current != null) {
            count++;
            current = current.nxt;
        }
        return count;
    }

    public boolean remove(int idx) {
        if (root.nxt == null || idx < 0) {
            return false;
        }

        Node<T> curr = root;
        int count = 0;

        while (curr.nxt != null) {
            if (count == idx) {
                curr.nxt = curr.nxt.nxt;
                return true;
            }
            count++;
            curr = curr.nxt;
        }
        return false;
    }

    public T get(int idx) {
        if (root.nxt == null || idx < 0) return null;

        Node<T> curr = root.nxt;
        int count = 0;

        while (curr != null) {
            if (count == idx) {
                return curr.val;
            }
            count++;
            curr = curr.nxt;
        }
        return null;
    }


    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> curr = root.nxt;


            public boolean hasNext() {
                return curr != null;
            }


            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                T value = curr.val;
                curr = curr.nxt;
                return value;
            }
        };
    }
}
