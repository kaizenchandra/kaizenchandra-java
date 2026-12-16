# LeetCode 445 — Add Two Numbers II

## 1. Problem Statement

Two nonempty singly linked lists represent nonnegative decimal integers with their most significant digits first. Return a new list in the same order representing their sum. The implementation preserves both inputs and does not reverse either one.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 445 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Decimal addition, output-buffer reuse |
| Data Structures | New output nodes |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/add-two-numbers-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `l1=[7,2,4,3], l2=[5,6,4]` | `[7,8,0,7]` | 7243+564=7807. |
| `l1=[9,9], l2=[1]` | `[1,0,0]` | Carry produces a new leading digit. |

### Constraints

- Each input contains 1 through 100 nodes, every value is a digit from 0 through 9, and there are no leading zeros other than the single-node zero.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Digit pairing can be done from the front if the lists are aligned by length, even though carry propagation needs to go the opposite direction.

### 2.2 Pattern Recognition

The input order conflicts with carry direction. The returned list itself can hold unnormalized sums in reverse order, so extra stacks are unnecessary.

### 2.3 Optimal Strategy

Measure lengths and walk their aligned digit columns most-significant first. Prepend each raw column sum into the output buffer. Then process that reversed chain from least-significant to most, normalizing each digit and reversing its links into final order.

### 2.4 Why This Approach?

Every temporary node becomes an output node. The input lists stay unchanged and a possible final carry creates only one additional output digit.

## 3. Interview Explanation

I would align the numbers by measuring their lengths. While one list has more digits remaining, I read from that list alone, treating the other digit as zero. When the remaining lengths match, I add paired digits. Because I am reading from the most significant end, I cannot finalize carries yet. I prepend every raw sum to a new result chain, making that chain least-significant first. Then I walk it from the front, add the carry, write the remainder modulo ten, and reverse each node's link into the final direction. If a carry remains, I prepend its digit. That reuses the result nodes as the working buffer, preserves both inputs, and takes linear time with constant extra state.

## 4. Step-by-Step Algorithm

1. Measure both input lengths.
2. While at least one digit remains, consume the next digit from every list whose remaining length equals the greatest remaining length.
3. Prepend that raw sum to a new list.
4. Walk the reversed raw list, adding carry, setting the digit residue, and prepending each normalized node to the forward output.
5. Prepend a final carry node when it exists.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        int left = length(l1);
        int right = length(l2);
        ListNode reversed = null;
        while (left > 0 || right > 0) {
            boolean useLeft = left >= right;
            boolean useRight = right >= left;
            int sum = 0;
            if (useLeft) {
                sum += l1.val;
                l1 = l1.next;
                left--;
            }
            if (useRight) {
                sum += l2.val;
                l2 = l2.next;
                right--;
            }
            ListNode digit = new ListNode(sum);
            digit.next = reversed;
            reversed = digit;
        }

        int carry = 0;
        ListNode result = null;
        while (reversed != null) {
            ListNode next = reversed.next;
            int sum = reversed.val + carry;
            reversed.val = sum % 10;
            carry = sum / 10;
            reversed.next = result;
            result = reversed;
            reversed = next;
        }
        if (carry != 0) {
            ListNode leading = new ListNode(carry);
            leading.next = result;
            result = leading;
        }
        return result;
    }

    private int length(ListNode node) {
        int length = 0;
        while (node != null) {
            length++;
            node = node.next;
        }
        return length;
    }
}
```

### Code Explanation

Compute both consumption decisions before changing either length. During normalization, save the next raw node before changing its link.

## 6. Detailed Dry Run

### 6.1 Input

`l1=[7,2,4,3], l2=[5,6,4]`.

### 6.2 Initial State

Lengths are 4 and 3, and no output nodes exist yet.

```mermaid
flowchart LR
    A["Forward column sums: 7,7,10,7"] --> B["Raw output chain: 7→10→7→7"]
    B -->|"Normalize and reverse"| C["Final chain: 7→8→0→7"]
```

### 6.3 Execution Trace

| Phase | Values processed | Working state |
| --- | --- | --- |
| Pair columns | 7+0, 2+5, 4+6, 3+4 | Raw reversed list [7,10,7,7] |
| Normalize | 7+0 | Final prefix [7], carry 0 |
| Normalize | 10+0 | Final prefix [0,7], carry 1 |
| Normalize | 7+1 | Final prefix [8,0,7], carry 0 |
| Normalize | 7+0 | Final prefix [7,8,0,7], carry 0 |

### 6.4 Final State and Output

Return `[7,8,0,7]`.

## 7. Correctness Reasoning

Remaining lengths determine which digit columns are aligned, so the first pass creates the exact sum coefficient for every position. Prepending those nodes gives the required least-significant-first order. The second pass maintains the standard decimal carry invariant: a coefficient plus incoming carry determines the normalized digit and next carry. Reversing processed links restores most-significant-first order, and the optional leading carry accounts for any new column.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both zero | `[0]+[0]` | `[0]` | Preserve one zero node. |
| Long carry | `[9,9]+[1]` | `[1,0,0]` | Carry extends length. |
| Unequal lengths | `[1,2,3]+[0]` | `[1,2,3]` | Align with virtual zeros. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Most-significant-first traversal requires deferring carry or changing storage order.

### 9.2 Problem-Solving Mental Model

Separate column alignment from arithmetic normalization, then reuse the intended output nodes.

### 9.3 Key Insight to Remember

Build raw output least-significant-first, normalize, and reverse only that new chain.

### 9.4 Common Mistakes and Pitfalls

Do not update one remaining length before deciding which other list participates in the same column.

### 9.5 Interviewer Expectations

Explain input preservation, carry direction, and how output-buffer reuse meets constant auxiliary space.

### 9.6 Pattern Transfer

Add Two Numbers (2) receives the digits in carry-friendly reverse order already.

### 9.7 Memory Hook

Align forward, store reversed raw sums, then carry and reverse.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m+n).** Measure m and n, align and combine their digits, then normalize and rewire at most max(m,n)+1 output nodes.

### 10.2 Space Complexity

**O(1) auxiliary.** Only scalar state beyond the nodes that become the returned list. **O(max(m,n)) output.** Return at most max(m,n)+1 digits in new nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m+n) | Measure m and n, align and combine their digits, then normalize and rewire at most max(m,n)+1 output nodes. |
| Auxiliary Space | O(1) | Only scalar state beyond the nodes that become the returned list. |
| Output Space | O(max(m,n)) | Return at most max(m,n)+1 digits in new nodes. |

## 11. Quick Revision Notes

- Pattern is forward alignment with a backward carry pass.
- Only new output nodes are ever rewired.
- Time O(m+n). Auxiliary space O(1).
- Align forward, store reversed raw sums, then carry and reverse.

## 12. References

- [LeetCode 445 — Add Two Numbers II](https://leetcode.com/problems/add-two-numbers-ii/description/)
