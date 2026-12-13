package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.model.ListNode;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * LeetCode 19. Remove Nth Node From End of List.
 * Removes one node in place using its position from the end and returns the head.
 *
 * @see <a href="https://leetcode.com/problems/remove-nth-node-from-end-of-list/description/">LeetCode problem</a>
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
     * <h2>Approach: One-Pass Removal with an Offset Pair of Pointers</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I want the predecessor of the nth node from the tail. I put a dummy before the head and move the
     * fast pointer n steps ahead of the predecessor pointer. Then I move both together until fast reaches
     * the tail. The fixed gap tells me which link to bypass. This takes linear time and constant extra
     * space, and the dummy makes removing the head use the same operation as removing any other node.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A fixed gap of n links from the predecessor to the tail identifies the node to remove.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Require positive {@code n} , create {@code dummy} , and advance {@code fast} by n nodes,
     *       checking for exhaustion.</li>
     *   <li>Keep {@code previous} at the dummy until the gap is established.</li>
     *   <li>Advance both until {@code fast.next == null} .</li>
     *   <li>Call {@code unlinkNext(previous)} and return {@code dummy.next} .</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code fast} travels to the tail without first counting list length.</li>
     *   <li>{@code previous.next} is the target, and its next reference is copied into the predecessor
     *       link.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: head = [1, 2, 3, 4], n = 2
     * Start: both cursors effectively at dummy. Advance fast to node 2.
     * Move fast to 3 and previous to 1, then fast to 4 and previous to 2.
     * Unlink previous.next, node 3.
     * Output: [1, 2, 4].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Both pointers advance equally after the gap is set. With fast at the last node, the predecessor lies
     * n links before it, so its successor is nth from the end.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + L) worst case for L nodes. A nonpositive position throws before traversal.</li>
     *   <li><b>Auxiliary space.</b> O(1) including the dummy. Output reuses input nodes.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>If n equals list length, {@code previous} stays at the dummy and the head is removed.</li>
     *   <li>Nonpositive n or a position beyond the length throws {@code IllegalArgumentException} .</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Avoids a separate length pass, and invalid positions are detected before mutation.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Mutates links in the supplied list and assumes the list is acyclic. Counting first can make
     *       the index arithmetic easier to inspect.</li>
     * </ul>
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
     * <h2>Approach: Length Counting and Predecessor Traversal</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I count all nodes first so I can convert the nth position from the end to a forward offset. Starting
     * at a dummy node, I move length minus n steps to reach the predecessor and bypass its next link. The
     * first pass also lets me reject invalid positions before the change. The total time is linear, with
     * one dummy and constant cursor state.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * A position from the end determines a forward index once the total length is known.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Traverse from {@code head} and count {@code length} .</li>
     *   <li>Check that n is positive and within the length.</li>
     *   <li>Create {@code dummy} and advance {@code previous} by {@code length - n} links.</li>
     *   <li>Unlink the next node and return the updated head reference.</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>The dummy serves as step zero for the predecessor walk.</li>
     *   <li>{@code requireValidPosition()} validates both ends of the permissible interval before
     *       {@code unlinkNext()} runs.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: head = [7, 8, 9], n = 3
     * Pass 1 counts length = 3. Validation passes.
     * Pass 2 starts at dummy, with length - n = 0 steps.
     * Unlink node 7 by updating dummy.next to node 8.
     * Output: [8, 9].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The node to remove has zero-based index {@code length - n} , so that many steps from the dummy reach
     * the preceding link. The bypass preserves the order of every other node.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + L) for L nodes, with L counting visits plus L - n predecessor steps on
     *       valid input.</li>
     *   <li><b>Auxiliary space.</b> O(1), and the result reuses input nodes.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>With n = 1, remove the tail. A one-node list returns null when n = 1.</li>
     *   <li>A null head or invalid n throws {@code IllegalArgumentException} .</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Gives a direct forward index and validates the position before editing links.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Performs a full length traversal even when n is nonpositive. Acyclic input is required, and
     *       valid inputs are mutated.</li>
     * </ul>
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
     * <h2>Approach: LIFO Stack of Node References</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I push node references while walking forward so I can revisit them from the tail. A dummy goes on
     * the stack first to handle removal of the head. After validating n, I pop n references. The last
     * popped node is the one to remove, and the new stack top is its predecessor. I update that link and
     * return the adjusted head. This gives linear time with linear working space as an alternative to
     * maintaining a moving gap.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Reverse order is available directly via a stack even though the list itself has only forward links.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Create {@code dummy} and push it and every real node into {@code nodes} .</li>
     *   <li>Validate n against {@code nodes.size() - 1} .</li>
     *   <li>Pop n entries and pass the remaining top to {@code unlinkNext()} .</li>
     *   <li>Return {@code dummy.next} .</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code ArrayDeque.push()} places later list nodes above earlier ones.</li>
     *   <li>{@code nodes.element()} reads the predecessor without removing it.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: head = [7, 8, 9, 10], n = 2
     * Stack top first: [10, 9, 8, 7, dummy]. Validate against length 4.
     * Pop 10, then 9. Top is now 8.
     * Bypass node 9 using node 8.
     * Output: [7, 8, 10].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * The stack order is the reverse of the list order. After n pops, its top precedes the last popped
     * node in the original list and is guaranteed to exist because it includes the dummy.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + L) for L nodes including amortized deque pushes and at most L pops.</li>
     *   <li><b>Auxiliary space.</b> O(1 + L) references and a dummy. The result reuses input nodes.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Removing the head leaves the dummy as the top.</li>
     *   <li>A null head or invalid n fails validation after stack construction.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Makes tail-to-head processing explicit without recursion.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Stores every reference, whereas offset pointers use constant space. Requires an acyclic list
     *       and mutates its links on a valid request.</li>
     * </ul>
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
     * <h2>Approach: Tail Distance Computed During Recursion Unwind</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * I walk recursively to the tail, passing each node as a possible predecessor. At the tail there are
     * zero nodes after it. Each returning call adds one, so the distance counts how many nodes originally
     * followed that predecessor. When the count equals n, I bypass its next node. Starting at a dummy
     * allows the same logic to remove the head. This uses linear time and stack space, which can be a
     * concern for very long lists.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Unwinding a forward recursion exposes positions in tail-to-head order.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Check that n is positive and create {@code dummy} .</li>
     *   <li>Descend using {@code removeAfter(previous.next, n)} until the current predecessor has no next
     *       node.</li>
     *   <li>Add one to the returned distance and unlink at equality.</li>
     *   <li>Validate the total length returned to the caller and return {@code dummy.next} .</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code distance} is measured from the original suffix because every call returns its count
     *       computed before that frame's unlink.</li>
     *   <li>If n is too large, no frame hits it, and final validation throws without editing any link.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: head = [1, 2, 3], n = 2
     * Descend through dummy, node 1, node 2, node 3. At node 3 return 0.
     * At node 2, distance = 1. At node 1, distance = 2, so bypass node 2.
     * At dummy, distance = 3. Validation passes.
     * Output: [1, 3].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * Inductively the distance at each frame is the count of original nodes that follow its predecessor.
     * Exactly one valid frame has distance n, and its next node is the requested target.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + L) for L nodes and a positive position.</li>
     *   <li><b>Auxiliary space.</b> O(1 + L) call frames plus a dummy. The output reuses input nodes.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>For n equal to length, the dummy frame performs the unlink.</li>
     *   <li>Nonpositive n is rejected before recursion, and excessive n is rejected after traversal.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Expresses the tail offset directly through the return value without a separate collection.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Deep lists can exhaust the call stack. The offset-pointer version bounds auxiliary space. This
     *       method assumes acyclicity and mutates the input on valid requests.</li>
     * </ul>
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
