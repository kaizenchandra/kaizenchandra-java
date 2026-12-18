# LeetCode 2 — Add Two Numbers

## 1. Problem Statement

Two nonempty singly linked lists encode nonnegative decimal integers, with the ones digit at the head and each node holding one digit. Return their sum in the same least-significant-digit-first format. The solution leaves both input chains untouched.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Base-10 carry |
| Data Structures | Singly linked lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/add-two-numbers/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `l1 = [2,4,3], l2 = [5,6,4]` | `[7,0,8]` | The decoded calculation is 342 + 465 = 807. |
| `l1 = [9,9], l2 = [1]` | `[0,0,1]` | 99 + 1 produces a new highest digit. |

### Constraints

- Each input has 1 through 100 nodes.
- `0 <= Node.val <= 9`. The integers have no leading zeros in normal decimal order.
- The full values may far exceed built-in integer capacity, so keep the computation digitwise.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The head order already matches elementary addition. A column depends on the two current digits and at most one unit of carry from the previous column.

### 2.2 Pattern Recognition

A list for each digit and least-significant-first ordering suggest advancing the two heads in lockstep. Combining whole numbers would introduce a representation problem the input already solves.

### 2.3 Optimal Strategy

Simulate addition with a carry. Until both cursors and the carry are exhausted, append the current sum modulo ten to a fresh result and pass the quotient to the next round.

### 2.4 Why This Approach?

One visit per input node suffices. Building a fresh chain preserves the input and incurs only output allocations plus one sentinel.

## 3. Interview Explanation

The first nodes are the ones digits, which is the order I'd use to add on paper. I keep a pointer into each list and a carry. For each column I add whatever digits remain at those pointers and the carry from the previous column. I append the remainder modulo ten and use integer division by ten for the next carry. Once one list ends, I treat its missing digits as zeros. The loop also checks the carry, because a sum like ninety-nine plus one needs another output node after both input lists end. A dummy node lets me append every result digit in the same way. I visit each input node once and use only constant space besides the result.

## 4. Step-by-Step Algorithm

1. Create a dummy result node and point the output tail at it. Start the carry at zero.
2. While either input remains or the carry is nonzero, start the column total with the carry.
3. Add available input digits and advance their cursors.
4. Append the total modulo 10, move the tail, and calculate the next carry as total divided by 10.
5. Return the chain after the dummy.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        int carry = 0;

        while (l1 != null || l2 != null || carry != 0) {
            int total = carry;
            if (l1 != null) {
                total += l1.val;
                l1 = l1.next;
            }
            if (l2 != null) {
                total += l2.val;
                l2 = l2.next;
            }

            tail.next = new ListNode(total % 10);
            tail = tail.next;
            carry = total / 10;
        }
        return dummy.next;
    }
}
```

### Code Explanation

The two null checks permit different list lengths and avoid reading through a missing node. The largest possible column sum is 19, so the carry always fits in one digit.

## 6. Detailed Dry Run

### 6.1 Input

`l1 = [9,9]`, `l2 = [1]`.

### 6.2 Initial State

Both input pointers are at the head, `carry = 0`, and the result is empty.

```mermaid
flowchart LR
    L["First cursor"] --> A["9"] --> B["9"]
    R["Second cursor"] --> C["1"]
    T["Tail"] --> D["Dummy"]
```

### 6.3 Execution Trace

| Column | Left digit | Right digit | Carry in | Total | Carry out | Result digits |
| --- | --- | --- | --- | --- | --- | --- |
| 0 | 9 | 1 | 0 | 10 | 1 | `[0]` |
| 1 | 9 | absent | 1 | 10 | 1 | `[0,0]` |
| 2 | absent | absent | 1 | 1 | 0 | `[0,0,1]` |

### 6.4 Final State and Output

Both inputs are exhausted and the carry is zero. `[0,0,1]` encodes 100.

## 7. Correctness Reasoning

After `k` columns, the appended digits encode the sum of the inputs' lowest `k` digits modulo `10^k`, and the carry is the amount to pass to column `k`. This holds for zero columns. Splitting the next column total into quotient and remainder preserves it. When no input or carry is left, the produced chain encodes the entire sum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both zero | `[0], [0]` | `[0]` | Returns a single zero digit. |
| Unequal lengths | `[2], [3,4]` | `[5,4]` | Continues with one remaining cursor. |
| Carry chain | `[9,9], [1]` | `[0,0,1]` | Carry survives past both inputs. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Digits arrive from low to high significance and a bounded carry links adjacent columns.

### 9.2 Problem-Solving Mental Model

Identify the information one column needs from its predecessor. Carry is sufficient, regardless of the input lengths.

### 9.3 Key Insight to Remember

A missing digit contributes zero, while a remaining carry contributes another column.

### 9.4 Common Mistakes and Pitfalls

Stopping as soon as either cursor is null omits valid digits. Dropping the final carry loses the most significant digit.

### 9.5 Interviewer Expectations

Show how the loop handles uneven lists, preserves inputs, and appends the final carry without a separate traversal.

### 9.6 Pattern Transfer

LeetCode 7 — Reverse Integer also pulls decimal digits using remainder and division. Decimal arithmetic stays local even when the full number representation is constrained.

### 9.7 Memory Hook

Read a column, write a digit, pass the carry.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(max(m, n)) worst case.** Read every node of the lists of lengths m and n and process at most one final carry.

### 10.2 Space Complexity

**O(1) auxiliary.** The cursors, carry, tail and dummy head use constant space. **O(max(m, n)) output.** The fresh result has max(m, n) or max(m, n) + 1 digits.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(max(m, n)) worst case | Read every node of the lists of lengths m and n and process at most one final carry. |
| Auxiliary Space | O(1) | The cursors, carry, tail and dummy head use constant space. |
| Output Space | O(max(m, n)) | The fresh result has max(m, n) or max(m, n) + 1 digits. |

## 11. Quick Revision Notes

- Pattern and state — parallel list traversal and decimal carry.
- Invariant — the result prefix and carry account for every consumed column.
- Boundary — a carry may remain after both nulls.
- Pitfall — use an OR in the loop guard.
- Time O(max(m, n)) worst case. Auxiliary space O(1).
- Read a column, write a digit, pass the carry.

## 12. References

- [LeetCode 2 — Add Two Numbers](https://leetcode.com/problems/add-two-numbers/description/)
