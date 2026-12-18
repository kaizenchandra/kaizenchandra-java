# LeetCode 2181 — Merge Nodes in Between Zeros

## 1. Problem Statement

A linked list begins and ends with zero-valued nodes. For each pair of consecutive zero delimiters, replace the nodes between them with a single value equal to their sum. Return the resulting list of positive sums in segment order, with no zero nodes. The implementation overwrites and reconnects delimiter nodes.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2181 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Segment aggregation, in-place compaction |
| Data Structures | Current delimiter and scan pointers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/merge-nodes-in-between-zeros/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [0,3,1,0,4,5,2,0] | [4,11] | The sums come from 3+1 and 4+5+2. |
| [0,1,0,3,0,2,2,0] | [1,3,4] | Each group becomes one node. |

### Constraints

- 3 ≤ node count ≤ 200,000 and 0 ≤ Node.val ≤ 1000.
- The first and last nodes are zero and zeros are never adjacent. The sum of one group is at most 199,998,000 and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A zero delimiter certifies that the preceding group's sum is complete. Each group already has a unique leading delimiter node that can hold its sum.

### 2.2 Pattern Recognition

The input is a forward-only linked sequence split by sentinels. Use read and write references to perform each aggregation without allocating new nodes.

### 2.3 Optimal Strategy

Let write point at the leading delimiter for the current group. Read and sum positive values until reaching the closing zero. Put the sum in write. If no group follows, terminate write.next. Otherwise link write to the closing zero, which is the next group's leading delimiter, and start scanning after it.

### 2.4 Why This Approach?

The algorithm reuses group boundaries and bypasses the old positive nodes only after consuming them. No extra list or recursion is needed.

## 3. Interview Explanation

I would use the zero nodes as group boundaries and also reuse them for the output. The first zero is the write node for the first group, and a separate read pointer starts just after it. I add the positive values until I reach the next zero, then store the sum in the write node. If that zero is the tail, I terminate the output there. Otherwise the zero I just found is the leading delimiter for the next group. I link the finished output node directly to it, make it the new write node, and continue reading after it. The scan processes each value once and preserves group order. Since each group contains a positive value, the result has no zeros.

## 4. Step-by-Step Algorithm

1. Set write to the head and read to the head's successor.
2. For each group, add values while read is on a nonzero node, advancing it.
3. Write the completed sum into the leading delimiter.
4. If read is the final zero, set write.next to null and finish.
5. Otherwise link write.next to read, move write to that zero, and move read to the start of the next group. Return head.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode mergeNodes(ListNode head) {
        ListNode write = head;
        ListNode read = head.next;
        while (read != null) {
            int sum = 0;
            while (read.val != 0) {
                sum += read.val;
                read = read.next;
            }
            write.val = sum;
            if (read.next == null) {
                write.next = null;
                break;
            }
            write.next = read;
            write = read;
            read = read.next;
        }
        return head;
    }
}
```

### Code Explanation

At each outer iteration the scan begins inside a nonempty group and cannot pass the list end before finding a zero. Linking to the boundary cannot lose unread nodes because the boundary's next pointer is preserved until its own group has been read.

## 6. Detailed Dry Run

### 6.1 Input

head = [0,3,1,0,4,5,2,0].

### 6.2 Initial State

Let Z0, Z1, Z2 be the delimiters. write = Z0 and read points to 3.

```mermaid
flowchart LR
    A["Leading zero"] --> B["3"] --> C["1"] --> D["Next zero"] --> E["4,5,2"] --> F["Final zero"]
    G["Reused node: 4"] --> H["Reused node: 11"] --> I["null"]
```

### 6.3 Execution Trace

| Group | Values scanned | Boundary encountered | Output update | Next action |
| --- | --- | --- | --- | --- |
| 1 | 3,1 | Z1 | Z0.val=4, Z0.next=Z1 | Begin group at value 4 |
| 2 | 4,5,2 | Z2, tail | Z1.val=11, Z1.next=null | Finish |

### 6.4 Final State and Output

Return the original head, now leading [4,11]. The trailing sentinel is excluded.

## 7. Correctness Reasoning

At the start of each group, write is its original leading delimiter and all earlier groups are correctly represented by one sum node. The read pointer traverses precisely the intervening positive nodes until the next zero, so the written sum is exact. Linking to the closing boundary keeps the completed prefix and gives the next group its own leading delimiter. If no group remains, setting the next link to null leaves exactly the completed output. Induction establishes the segment order and all sums.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Smallest list | [0,1,0] | [1] | One reused node and tail removal. |
| Several short groups | [0,1,0,3,0,2,2,0] | [1,3,4] | Each boundary becomes one result node. |
| Long first group | [0,3,1,0,4,5,2,0] | [4,11] | Unread groups survive rewiring. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for sentinels that separate nonempty groups and a requirement to return one aggregate per group.

### 9.2 Problem-Solving Mental Model

Decide when a group is complete and which node can hold the result while preserving the scan position.

### 9.3 Key Insight to Remember

The zero that closes one group is the next group's reusable leading node.

### 9.4 Common Mistakes and Pitfalls

Reset the sum per group, do not append the final boundary, and connect output nodes only after reading the group.

### 9.5 Interviewer Expectations

Explain pointer ownership and why no unread node is lost during the graft.

### 9.6 Pattern Transfer

Other delimiter-separated lists can be compacted in place by reusing one already visited boundary per group.

### 9.7 Memory Hook

Compute each group into its leading zero.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Read all n linked nodes once and write one sum per segment.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep a scan pointer, a reused output node, and the sum of the current group. **O(1) additional node storage output.** The returned list reuses one delimiter per group. Its logical size is the number of groups.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Read all n linked nodes once and write one sum per segment. |
| Auxiliary Space | O(1) | Keep a scan pointer, a reused output node, and the sum of the current group. |
| Output Space | O(1) additional node storage | The returned list reuses one delimiter per group. Its logical size is the number of groups. |

## 11. Quick Revision Notes

- Pattern: one-pass linked-list compaction.
- Preserve the closing delimiter's successor for the next read.
- Terminate the final output node explicitly.
- Θ(n) time, O(1) auxiliary space.
- Compute each group into its leading zero.

## 12. References

- [LeetCode 2181 — Merge Nodes in Between Zeros](https://leetcode.com/problems/merge-nodes-in-between-zeros/description/)
