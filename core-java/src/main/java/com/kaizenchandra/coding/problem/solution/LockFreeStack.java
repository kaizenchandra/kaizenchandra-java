package com.kaizenchandra.coding.problem.solution;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/*
Implement a lock-free concurrent stack using CAS
Problem statement
Implement a thread-safe LIFO stack without using synchronized, ReentrantLock or an existing concurrent collection.

Requirements:
- Support concurrent push, pop and peek operations.
- Use AtomicReference and Compare-And-Set.
- Preserve linearizable operation semantics.
- Prevent lost updates and duplicate removals.
- Avoid node reuse that could introduce the ABA problem.
 */
public class LockFreeStack<T> {

    private static final class Node<T> {

        private final T value;
        private final Node<T> next;

        private Node(T value, Node<T> next) {
            this.value = value;
            this.next = next;
        }
    }

    private final AtomicReference<Node<T>> head =
            new AtomicReference<>();

    public void push(T value) {
        Objects.requireNonNull(value);

        while (true) {
            Node<T> currentHead = head.get();

            Node<T> newHead =
                    new Node<>(value, currentHead);

            if (head.compareAndSet(currentHead, newHead)) {
                return;
            }
        }
    }

    public Optional<T> pop() {

        while (true) {
            Node<T> currentHead = head.get();

            if (currentHead == null) {
                return Optional.empty();
            }

            Node<T> nextHead = currentHead.next;

            if (head.compareAndSet(currentHead, nextHead)) {
                return Optional.of(currentHead.value);
            }
        }
    }

    public Optional<T> peek() {
        Node<T> currentHead = head.get();

        return currentHead == null
                ? Optional.empty()
                : Optional.of(currentHead.value);
    }

    public boolean isEmpty() {
        return head.get() == null;
    }
}
