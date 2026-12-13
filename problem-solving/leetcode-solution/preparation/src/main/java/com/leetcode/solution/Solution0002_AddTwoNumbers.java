package com.leetcode.solution;

import com.kaizenchandra.problemsolving.model.ListNode;

/**
 * LeetCode 2. Add Two Numbers. Adds two integers represented by reverse-order digit lists and
 * returns a new list in the same order.
 *
 * <h2>Approach: Digit-by-Digit Linked List Addition</h2>
 *
 * <h3>Interview Explanation</h3>
 * <p>
 * I add the lists from their heads because they already start with the ones digit. At each column I
 * add the available digits and the previous carry. I append the ones digit of that sum and move any
 * tens digit into the next column. A dummy head lets me append every digit the same way. I keep
 * going while either input has digits or a carry remains. This takes one pass and only a few
 * working variables beyond the result nodes.
 * </p>
 *
 * <h3>Intuition</h3>
 * <p>
 * The two heads expose the same decimal place. Once its output digit is written, only the carry can
 * affect a higher place.
 * </p>
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Start with {@code carry = 0} and point {@code curr} at {@code dummy}.</li>
 *   <li>Start each column with the incoming carry. Add each available input digit and advance that
 *       input pointer.</li>
 *   <li>Append {@code sum % 10}, advance the output tail, and set {@code carry = sum / 10}.</li>
 *   <li>After all digits and carry are consumed, return {@code dummy.next}.</li>
 * </ol>
 *
 * <h3>Code Walkthrough</h3>
 * <ul>
 *   <li>{@code l1} and {@code l2} are cursors into the unprocessed digits. An exhausted cursor
 *       contributes zero.</li>
 *   <li>{@code l1 != null || l2 != null || carry != 0} also processes an extra carry-only
 *       column.</li>
 *   <li>{@code curr.next} links a fresh node each time. Advancing a cursor leaves the input nodes
 *       intact.</li>
 * </ul>
 *
 * <h3>Dry Run</h3>
 * <pre>
 * Input l1 = [9,9], l2 = [1]
 * Initially carry = 0, curr = dummy.
 * 9 + 1 + 0 = 10, append 0, carry = 1.
 * 9 + 0 + 1 = 10, append 0, carry = 1.
 * Both lists exhausted. Append 1 and set carry = 0.
 * Output [0,0,1].
 * </pre>
 *
 * <h3>Why This Approach Works</h3>
 * <p>
 * After each column, the output holds the computed lower digits and the carry is exactly the amount
 * transferred to the next column. Exhausting both lists and the carry completes the sum.
 * </p>
 *
 * <h3>Complexity Analysis</h3>
 * <ul>
 *   <li><b>Time complexity</b> is O(max(m, n)) for nonempty input lengths m and n. There is at most
 *       one extra carry iteration.</li>
 *   <li><b>Auxiliary space complexity</b> is O(1) beyond O(max(m, n)) returned nodes.</li>
 * </ul>
 *
 * <h3>Edge Cases</h3>
 * <ul>
 *   <li>A zero input contributes zero in its only column.</li>
 *   <li>With two null heads the method returns null. The problem supplies nonempty lists.</li>
 * </ul>
 *
 * <h3>Advantages</h3>
 * <ul>
 *   <li>Handles different input lengths without padding or converting the lists into bounded Java
 *       integers.</li>
 * </ul>
 *
 * <h3>Limitations and Trade-offs</h3>
 * <ul>
 *   <li>Requires acyclic lists containing digits from 0 through 9. Cycles prevent termination and
 *       arbitrary values can invalidate digit and carry arithmetic.</li>
 * </ul>
 *
 * <p><a href="https://leetcode.com/problems/add-two-numbers/">LeetCode problem</a></p>
 */
public class Solution0002_AddTwoNumbers {
    public ListNode addTwoNumbers(ListNode l1, ListNode l2){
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
