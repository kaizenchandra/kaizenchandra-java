package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.model.ListNode;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Remove Nth Node From End of List. Each approach removes one node in place and returns the head.
 */
public class Solution0019 {

    private static void unlinkNext(ListNode previous) {
        previous.next = previous.next.next;
    }

    private static void requirePositivePosition(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be positive");
        }
    }

    private static void requireValidPosition(int n, int length) {
        requirePositivePosition(n);
        if (n > length) {
            throw new IllegalArgumentException("n exceeds the list length");
        }
    }

    /**
     * Maintains a gap of n nodes in one pass using O(1) auxiliary space.
     */
    public record Solution() {
        public ListNode removeNthFromEnd(ListNode head, int n) {
            requirePositivePosition(n);
            ListNode dummy = new ListNode(0, head);
            ListNode fast = dummy;
            for (int step = 0; step < n; step++) {
                fast = fast.next;
                if (fast == null) {
                    throw new IllegalArgumentException("n exceeds the list length");
                }
            }

            ListNode previous = dummy;
            while (fast.next != null) {
                fast = fast.next;
                previous = previous.next;
            }

            unlinkNext(previous);
            return dummy.next;
        }
    }

    /**
     * Counts the list and then walks to the predecessor in O(length) time and O(1) space.
     */
    public record TwoPass() {
        public ListNode removeNthFromEnd(ListNode head, int n) {
            int length = 0;
            for (ListNode node = head; node != null; node = node.next) {
                length++;
            }
            requireValidPosition(n, length);

            ListNode dummy = new ListNode(0, head);
            ListNode previous = dummy;
            for (int step = 0; step < length - n; step++) {
                previous = previous.next;
            }
            unlinkNext(previous);
            return dummy.next;
        }
    }

    /**
     * Pops n nodes to find the predecessor in O(length) time and O(length) space.
     */
    public record StackBased() {
        public ListNode removeNthFromEnd(ListNode head, int n) {
            ListNode dummy = new ListNode(0, head);
            Deque<ListNode> nodes = new ArrayDeque<>();
            for (ListNode node = dummy; node != null; node = node.next) {
                nodes.push(node);
            }
            requireValidPosition(n, nodes.size() - 1);

            for (int step = 0; step < n; step++) {
                nodes.pop();
            }
            unlinkNext(nodes.element());
            return dummy.next;
        }
    }

    /**
     * Counts from the tail while unwinding in O(length) time and O(length) call stack space.
     */
    public record Recursive() {
        private static int removeAfter(ListNode previous, int n) {
            if (previous.next == null) {
                return 0;
            }

            int distance = removeAfter(previous.next, n) + 1;
            if (distance == n) {
                unlinkNext(previous);
            }
            return distance;
        }

        public ListNode removeNthFromEnd(ListNode head, int n) {
            requirePositivePosition(n);
            ListNode dummy = new ListNode(0, head);
            int length = removeAfter(dummy, n);
            requireValidPosition(n, length);
            return dummy.next;
        }
    }
}
