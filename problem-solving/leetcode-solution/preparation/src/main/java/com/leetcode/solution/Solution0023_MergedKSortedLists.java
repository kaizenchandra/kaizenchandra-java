package com.leetcode.solution;

import com.kaizenchandra.problemsolving.model.ListNode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.PriorityQueue;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * LeetCode 23. Merge an array of linked lists that are each sorted in nondecreasing order.
 * Return the head of a single sorted linked list, or {@code null} if all input lists are empty.
 */
public class Solution0023_MergedKSortedLists {

    /**
     * Merges lists by keeping their smallest unmerged nodes in a min-heap.
     *
     * <h2>Approach</h2>
     * <p>Priority queue of list heads.</p>
     * <h3>Interview Explanation</h3>
     * <p>Each sorted list's first unmerged node is its smallest remaining node. The heap
     * identifies the smallest of those candidates, so I can choose the next output node
     * without scanning every list.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Insert every non-null head into a min-heap ordered by node value.</li>
     *   <li>Remove the smallest node, append it, and enqueue its successor if present.</li>
     *   <li>Repeat until the heap is empty. This relinks the original nodes.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Lists: [1,4], [2,3], []
     * Poll 1 and offer 4. Poll 2 and offer 3. Poll 3 and then 4.
     * Result: [1,2,3,4].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(k + N log(k + 1)) time and O(min(k, N)) auxiliary space for k lists and N nodes.</p>
     */
    public record PQSolution() {
        public ListNode mergeKLists(ListNode[] lists) {
            PriorityQueue<ListNode> heads = new PriorityQueue<>(Comparator.comparingInt(node -> node.val));
            for (ListNode head : lists) {
                if (head != null) {
                    heads.offer(head);
                }
            }

            ListNode dummy = new ListNode();
            ListNode tail = dummy;
            while (!heads.isEmpty()) {
                ListNode next = heads.poll();
                if (next.next != null) {
                    heads.offer(next.next);
                }
                tail.next = next;
                tail = next;
            }
            return dummy.next;
        }
    }

    /**
     * Collects values, sorts them, and builds a fresh list.
     *
     * <h2>Approach</h2>
     * <p>Flatten and sort with a list of values.</p>
     * <h3>Interview Explanation</h3>
     * <p>I can reduce merging to sorting all the values together. This gives a simple baseline
     * and lets me build the output without changing the original nodes.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Traverse every list and add each value to an array-backed list.</li>
     *   <li>Sort the values in ascending order.</li>
     *   <li>Append one new node per value and return the head.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Lists: [1,4], [2,3], []
     * Collected values: [1,4,2,3]. Sorted values: [1,2,3,4].
     * Return fresh nodes containing [1,2,3,4].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(k + N log(N + 1)) time and O(N) auxiliary space, excluding the new output nodes.</p>
     */
    public record BruteForceSolution() {
        public ListNode mergeKLists(ListNode[] lists) {
            List<Integer> values = new ArrayList<>();
            for (ListNode head : lists) {
                for (ListNode node = head; node != null; node = node.next) {
                    values.add(node.val);
                }
            }

            values.sort(null);
            ListBuilder result = new ListBuilder();
            for (int value : values) {
                result.append(value);
            }
            return result.head();
        }
    }

    /**
     * Builds the merged list by reading sorted primitive values from an iterator.
     *
     * <h2>Approach</h2>
     * <p>Flatten and sort with an {@link IntStream} and a primitive iterator.</p>
     * <h3>Interview Explanation</h3>
     * <p>I express traversal and sorting as stream operations, then use a loop to wire the
     * new nodes. The sort still buffers all values, and the primitive stream avoids boxing them.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Flatten the non-null nodes of each list into a stream of primitive values.</li>
     *   <li>Sort the stream and take its primitive iterator.</li>
     *   <li>Read one value at a time and append a freshly allocated node.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Lists: [1,4], [2,3], []
     * The flattening stage emits 1,4,2,3. The iterator yields 1,2,3,4.
     * Append those four values and return [1,2,3,4].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(k + N log(N + 1)) time and O(N) auxiliary space, excluding the new output nodes.</p>
     */
    public record Solution() {
        public ListNode mergeKLists(ListNode[] lists) {
            PrimitiveIterator.OfInt values = sortedValues(lists).iterator();
            ListBuilder result = new ListBuilder();
            while (values.hasNext()) {
                result.append(values.nextInt());
            }
            return result.head();
        }
    }

    /**
     * Collects sorted primitive values directly into a linked list.
     *
     * <h2>Approach</h2>
     * <p>Sorted primitive stream with a mutable list collector.</p>
     * <h3>Interview Explanation</h3>
     * <p>A builder holds both ends needed to append values in constant time. A collector can
     * accumulate sorted values into that builder and concatenate two ordered builders by
     * updating one link.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Flatten and sort the input values as an {@link IntStream}.</li>
     *   <li>Collect by appending each value to a builder. The combiner links a nonempty
     *       right-hand builder after the left-hand builder.</li>
     *   <li>Return the first real node from the collected builder.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Lists: [1,4], [2,3], []
     * The sorted stream emits 1,2,3,4. The sequential collector appends those values
     * to one builder and returns [1,2,3,4].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(k + N log(N + 1)) time and O(N) auxiliary space, excluding the new output nodes.</p>
     */
    public record CustomCollector() {
        public ListNode mergeKLists(ListNode[] lists) {
            return sortedValues(lists)
                    .collect(ListBuilder::new, ListBuilder::append, ListBuilder::merge)
                    .head();
        }
    }

    /**
     * Merges the next list into an accumulated sorted list.
     *
     * <h2>Approach</h2>
     * <p>Sequential two-list merging.</p>
     * <h3>Interview Explanation</h3>
     * <p>I start with an empty sorted result and merge each input into it. The standard
     * two-list merge keeps the result sorted after every iteration.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize the merged head to {@code null}.</li>
     *   <li>For each input list, merge its head with the accumulated result using two pointers.</li>
     *   <li>Return the final head. The merge relinks the original nodes.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Lists: [1,4], [2,3], []
     * The first merge gives [1,4], the second gives [1,2,3,4], and the third keeps that result.
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(k + kN) worst-case time and O(1) auxiliary space.</p>
     */
    public record SequentialMergeSolution() {
        public ListNode mergeKLists(ListNode[] lists) {
            ListNode merged = null;
            for (ListNode head : lists) {
                merged = mergeTwoLists(merged, head);
            }
            return merged;
        }
    }

    /**
     * Merges pairs of lists through a balanced recursion tree.
     *
     * <h2>Approach</h2>
     * <p>Divide and conquer with two-list merging.</p>
     * <h3>Interview Explanation</h3>
     * <p>I merge similarly sized groups of lists so that nodes participate in at most one
     * merge at each level. The balanced grouping keeps the number of levels logarithmic.</p>
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Return {@code null} for an empty range and the original head for a single-list range.</li>
     *   <li>Split a larger range into two halves and recursively merge each one.</li>
     *   <li>Relink the two sorted results by taking the smaller head until one list runs out.</li>
     * </ol>
     * <h3>Dry Run</h3>
     * <pre>
     * Lists: [1,4], [2,3], []
     * Merge [2,3] with [] to get [2,3].
     * Merge [1,4] with [2,3] to return [1,2,3,4].
     * </pre>
     * <h3>Time and Space Complexity</h3>
     * <p>O(k + N log(k + 1)) time and O(log(k + 1)) auxiliary recursion space for nonempty input.</p>
     */
    public record DivideAndConquerSolution() {
        public ListNode mergeKLists(ListNode[] lists) {
            return mergeRange(lists, 0, lists.length);
        }

        private ListNode mergeRange(ListNode[] lists, int start, int end) {
            if (start == end) {
                return null;
            }
            if (end - start == 1) {
                return lists[start];
            }

            int middle = start + (end - start) / 2;
            return mergeTwoLists(mergeRange(lists, start, middle), mergeRange(lists, middle, end));
        }
    }

    private static ListNode mergeTwoLists(ListNode left, ListNode right) {
        ListNode dummy = new ListNode();
        ListNode tail = dummy;
        while (left != null && right != null) {
            if (left.val <= right.val) {
                tail.next = left;
                left = left.next;
            } else {
                tail.next = right;
                right = right.next;
            }
            tail = tail.next;
        }
        tail.next = left != null ? left : right;
        return dummy.next;
    }

    private static IntStream sortedValues(ListNode[] lists) {
        return Arrays.stream(lists)
                .flatMap(head -> Stream.iterate(head, Objects::nonNull, node -> node.next))
                .mapToInt(node -> node.val)
                .sorted();
    }

    private static final class ListBuilder {
        private final ListNode dummy = new ListNode();
        private ListNode tail = dummy;

        void append(int value) {
            tail.next = new ListNode(value);
            tail = tail.next;
        }

        void merge(ListBuilder other) {
            ListNode otherHead = other.head();
            if (otherHead != null) {
                tail.next = otherHead;
                tail = other.tail;
            }
        }

        ListNode head() {
            return dummy.next;
        }
    }
}
