package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0002;
import com.kaizenchandra.problemsolving.model.ListNode;

/**
 * LeetCode 2. Add Two Numbers.
 * Adds two numbers represented by least-significant-digit-first linked lists.
 *
 * @see <a href="https://leetcode.com/problems/add-two-numbers/description/">LeetCode problem</a>
 */
public class Solution0002 {

    /**
     * <h2>Approach: Digit-by-Digit Linked-List Addition</h2>
     *
     * <h3>Interview Explanation</h3>
     * <p>
     * Each list stores its least significant digit first, so I can add the numbers in the same order I
     * receive the nodes. At each position I add the available digits and the incoming carry, append one
     * digit, and carry the quotient forward. I keep a dummy node so appending the first digit follows the
     * same path as any other append. The loop also runs for a leftover carry. Work is linear in the longer
     * input, with constant working space beyond the new result list.
     * </p>
     *
     * <h3>Intuition</h3>
     * <p>
     * Reducing a column sum modulo ten gives the current digit. Its quotient by ten is the amount owed to
     * the next column.
     * </p>
     *
     * <h3>Algorithm</h3>
     * <ol>
     *   <li>Initialize {@code dummy} , set {@code curr} to it, and clear {@code carry} .</li>
     *   <li>While an input node or carry remains, consume each available digit into {@code sum} .</li>
     *   <li>Append {@code sum % 10} , advance the tail, and compute {@code carry = sum / 10} .</li>
     *   <li>Return {@code dummy.next} .</li>
     * </ol>
     *
     * <h3>Code Walkthrough</h3>
     * <ul>
     *   <li>{@code l1} and {@code l2} are local cursors. At an exhausted list, the corresponding addition
     *       is skipped.</li>
     *   <li>{@code curr} is always the tail of the newly allocated result.</li>
     * </ul>
     *
     * <h3>Dry Run</h3>
     * <pre>
     * Input: l1 = [9, 9], l2 = [1]
     * Start: curr = dummy, carry = 0.
     * Sum 10: append 0, carry 1, l2 ends.
     * Sum 10: append 0, carry 1, l1 ends.
     * Sum 1: append 1, carry 0, stop.
     * Output: [0, 0, 1].
     * </pre>
     *
     * <h3>Why This Approach Works</h3>
     * <p>
     * After each step the appended nodes encode the finalized low-order digits, and the carry is exactly
     * the contribution required at the next position. The loop ends once no column remains.
     * </p>
     *
     * <h3>Complexity Analysis</h3>
     * <ul>
     *   <li><b>Time.</b> O(1 + max(m, n)) for input lengths m and n.</li>
     *   <li><b>Auxiliary space.</b> O(1). The new result has at most max(m, n) + 1 nodes.</li>
     * </ul>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Unequal lengths work because each cursor is checked separately.</li>
     *   <li>Two null heads return null, outside the problem's non-empty input contract.</li>
     * </ul>
     *
     * <h3>Advantages</h3>
     * <ul>
     *   <li>Supports values larger than primitive numbers and leaves input nodes intact.</li>
     * </ul>
     *
     * <h3>Limitations and Trade-offs</h3>
     * <ul>
     *   <li>Assumes acyclic lists with decimal digits. A cycle can keep the loop running, and out-of-range
     *       node values bypass digit validation.</li>
     * </ul>
     */
    record Solution() implements LeetcodeProblem0002 {
        @Override
        public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
            ListNode dummy = new ListNode(0);
            ListNode curr = dummy;
            int carry = 0;

            while (l1 != null || l2 != null || carry != 0) {
                int sum = carry;
                if (l1 != null) {
                    sum += l1.val;
                    l1 = l1.next;
                }
                if (l2 != null) {
                    sum += l2.val;
                    l2 = l2.next;
                }

                curr.next = new ListNode(sum % 10); // Attach new node to curr
                curr = curr.next;                   // Move curr forward
                carry = sum / 10;
            }

            return dummy.next;
        }
    }
}
