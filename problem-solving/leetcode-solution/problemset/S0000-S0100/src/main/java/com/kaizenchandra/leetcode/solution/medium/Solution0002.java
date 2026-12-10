package com.kaizenchandra.leetcode.solution.medium;

import com.kaizenchandra.problemsolving.api.LeetcodeProblem0002;
import com.kaizenchandra.problemsolving.model.ListNode;

public class Solution0002 {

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
