package com.leetcode.solution;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * LeetCode 146. Design a fixed-capacity least-recently-used cache. {@code get} returns
 * the value for a key, or -1 if absent. {@code put} inserts or updates a key. A successful
 * read or write marks the key most recently used, and inserting past capacity evicts the
 * least recently used key. Both operations must run in O(1) average time.
 */
public class Solution0146_LRUCache {

    /** Contains the direct-address implementation for the problem's bounded keys. */
    public class OptimalSolution {

        /**
         * Looks up bounded integer keys directly and stores recency in a linked list.
         *
         * <h2>Approach</h2>
         * <p>Direct-address array with a doubly linked list.</p>
         * <h3>Interview Explanation</h3>
         * <p>The allowed keys are integers from 0 through 10,000, so a key can index its
         * node directly. A doubly linked list lets me move any node to the most recent end
         * or remove the oldest node by rewiring a constant number of links.</p>
         * <h3>Algorithm</h3>
         * <ol>
         *   <li>Index nodes by key and keep the most recent node next to the head sentinel.</li>
         *   <li>On a hit or an update, look up the node and move it to the front.</li>
         *   <li>For an insertion at capacity, remove the last real node and clear its array
         *       slot. Insert the new node at the front and record it in the array.</li>
         * </ol>
         * <h3>Dry Run</h3>
         * <pre>
         * Capacity 2. put(1,10), put(2,20) makes recency order [2,1], newest first.
         * get(1) returns 10 and moves 1 to the front, giving [1,2].
         * put(3,30) evicts 2, leaving [3,1]. get(2) returns -1.
         * </pre>
         * <h3>Time and Space Complexity</h3>
         * <p>O(1) worst-case time per get or put. If U is the key range size and C is capacity,
         * construction takes O(U) time and total space is O(U + min(C, U)).</p>
         */
        public class LRUCache {
            private static final int MAX_KEY = 10_000;

            private final Node[] nodesByKey = new Node[MAX_KEY + 1];
            private final RecencyList recency = new RecencyList();
            private final int capacity;
            private int size;

            public LRUCache(int capacity) {
                this.capacity = capacity;
            }

            public int get(int key) {
                Node node = nodesByKey[key];
                if (node == null) {
                    return -1;
                }

                recency.moveToFront(node);
                return node.value;
            }

            public void put(int key, int value) {
                if (capacity == 0) {
                    return;
                }

                Node node = nodesByKey[key];
                if (node != null) {
                    node.value = value;
                    recency.moveToFront(node);
                    return;
                }

                if (size == capacity) {
                    Node evicted = recency.removeLast();
                    nodesByKey[evicted.key] = null;
                } else {
                    size++;
                }

                Node entry = new Node(key, value);
                nodesByKey[key] = entry;
                recency.addFirst(entry);
            }
        }
    }

    /**
     * Lets the collection track access order and remove the oldest entry.
     *
     * <h2>Approach</h2>
     * <p>Access-ordered {@link LinkedHashMap}.</p>
     * <h3>Interview Explanation</h3>
     * <p>An access-ordered linked hash map moves an accessed entry to the newest end.
     * Its insertion hook can remove the eldest entry when the cache grows past capacity.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Create a linked hash map with access order enabled.</li>
     *   <li>Use {@code getOrDefault} for reads and {@code put} for writes.</li>
     *   <li>Allow {@code removeEldestEntry} to evict when the map size exceeds capacity.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Capacity 2. put(1,10), put(2,20) yields [1,2] from oldest to newest.
     * get(1) returns 10 and gives [2,1]. put(3,30) evicts 2 and leaves [1,3].
     * get(2) returns -1.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(1) expected amortized time per operation and O(C) space for capacity C.</p>
     */
    public class LRUCache {
        public final int capacity;
        private final Map<Integer, Integer> cache;

        public LRUCache(int capacity) {
            this.capacity = capacity;
            this.cache = new LinkedHashMap<>(capacity, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) {
                    return size() > LRUCache.this.capacity;
                }
            };
        }

        public int get(int key) {
            return cache.getOrDefault(key, -1);
        }

        public void put(int key, int value) {
            cache.put(key, value);
        }
    }

    /**
     * Finds nodes through a hash map and maintains recency explicitly.
     *
     * <h2>Approach</h2>
     * <p>Hash map with a doubly linked list.</p>
     * <h3>Interview Explanation</h3>
     * <p>I use a hash map to find a node by key and a doubly linked list to order entries
     * by how recently they were used. The list supports moving a known node and retrieving
     * the least recent node without walking the list.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Store every current entry in the map and at one position in the recency list.</li>
     *   <li>On a hit or an update, move the existing node to the front.</li>
     *   <li>Before inserting a new key into a full cache, remove the last node from the list
     *       and its key from the map. Add the new node to both structures.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Capacity 2. put(1,10), put(2,20) yields [2,1] from newest to oldest.
     * put(1,11) updates 1 and gives [1,2]. put(3,30) evicts 2 and leaves [3,1].
     * get(1) returns 11, and get(2) returns -1.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(1) expected amortized time per operation and O(C) space for capacity C.</p>
     */
    public static class HashMapLRUCache {
        private final Map<Integer, Node> nodesByKey = new HashMap<>();
        private final RecencyList recency = new RecencyList();
        private final int capacity;

        public HashMapLRUCache(int capacity) {
            this.capacity = capacity;
        }

        public int get(int key) {
            Node node = nodesByKey.get(key);
            if (node == null) {
                return -1;
            }

            recency.moveToFront(node);
            return node.value;
        }

        public void put(int key, int value) {
            if (capacity == 0) {
                return;
            }

            Node node = nodesByKey.get(key);
            if (node != null) {
                node.value = value;
                recency.moveToFront(node);
                return;
            }

            if (nodesByKey.size() == capacity) {
                Node evicted = recency.removeLast();
                nodesByKey.remove(evicted.key);
            }

            Node entry = new Node(key, value);
            nodesByKey.put(key, entry);
            recency.addFirst(entry);
        }
    }

    private static final class Node {
        private final int key;
        private int value;
        private Node previous;
        private Node next;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private static final class RecencyList {
        private final Node head = new Node(0, 0);
        private final Node tail = new Node(0, 0);

        RecencyList() {
            head.next = tail;
            tail.previous = head;
        }

        void addFirst(Node node) {
            node.previous = head;
            node.next = head.next;
            head.next.previous = node;
            head.next = node;
        }

        void moveToFront(Node node) {
            unlink(node);
            addFirst(node);
        }

        Node removeLast() {
            Node node = tail.previous;
            unlink(node);
            return node;
        }

        private void unlink(Node node) {
            node.previous.next = node.next;
            node.next.previous = node.previous;
        }
    }
}
