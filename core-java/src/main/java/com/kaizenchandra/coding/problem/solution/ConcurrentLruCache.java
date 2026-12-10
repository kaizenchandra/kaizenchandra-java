package com.kaizenchandra.coding.problem.solution;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public final class ConcurrentLruCache<K, V> {

    private static final class Node<K, V> {

        private final K key;

        private V value;

        private Node<K, V> previous;
        private Node<K, V> next;

        private Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;

    private final Map<K, Node<K, V>> entries =
            new HashMap<>();

    private final ReentrantLock lock =
            new ReentrantLock();

    private final Node<K, V> head =
            new Node<>(null, null);

    private final Node<K, V> tail =
            new Node<>(null, null);

    public ConcurrentLruCache(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be positive");
        }

        this.capacity = capacity;

        head.next = tail;
        tail.previous = head;
    }

    public Optional<V> get(K key) {
        Objects.requireNonNull(key);

        lock.lock();

        try {
            Node<K, V> node = entries.get(key);

            if (node == null) {
                return Optional.empty();
            }

            moveToFront(node);

            return Optional.of(node.value);

        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);

        lock.lock();

        try {
            Node<K, V> existing = entries.get(key);

            if (existing != null) {
                existing.value = value;

                moveToFront(existing);

                return;
            }

            if (entries.size() == capacity) {
                evictLeastRecentlyUsed();
            }

            Node<K, V> node =
                    new Node<>(key, value);

            entries.put(key, node);

            addToFront(node);

        } finally {
            lock.unlock();
        }
    }

    public Optional<V> remove(K key) {
        Objects.requireNonNull(key);

        lock.lock();

        try {
            Node<K, V> node = entries.remove(key);

            if (node == null) {
                return Optional.empty();
            }

            unlink(node);

            return Optional.of(node.value);

        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();

        try {
            return entries.size();

        } finally {
            lock.unlock();
        }
    }

    public List<K> keysMostRecentFirst() {
        lock.lock();

        try {
            List<K> keys =
                    new ArrayList<>(entries.size());

            Node<K, V> current = head.next;

            while (current != tail) {
                keys.add(current.key);

                current = current.next;
            }

            return List.copyOf(keys);

        } finally {
            lock.unlock();
        }
    }

    private void moveToFront(Node<K, V> node) {
        unlink(node);
        addToFront(node);
    }

    private void addToFront(Node<K, V> node) {

        node.previous = head;
        node.next = head.next;

        head.next.previous = node;
        head.next = node;
    }

    private void unlink(Node<K, V> node) {

        node.previous.next = node.next;
        node.next.previous = node.previous;

        node.previous = null;
        node.next = null;
    }

    private void evictLeastRecentlyUsed() {

        Node<K, V> victim = tail.previous;

        entries.remove(victim.key);

        unlink(victim);
    }
}