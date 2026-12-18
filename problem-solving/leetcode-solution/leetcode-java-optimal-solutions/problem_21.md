# LeetCode 21 — Merge Two Sorted Lists

## 1. Problem Statement

Merge two nondecreasing singly linked lists and return the head of the merged nondecreasing chain. Reuse the supplied nodes by splicing their links. Both lists may be empty, and duplicate values must all survive.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 21 |
| Difficulty | Easy |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Greedy merge |
| Data Structures | Singly linked lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/merge-two-sorted-lists/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,4], [1,3,4]` | `[1,1,2,3,4,4]` | Duplicates are retained from both chains. |
| `[], [0]` | `[0]` | The only nonempty chain can be reused immediately. |

### Constraints

- The list lengths are in the range 0 through 50.
- `-100 <= Node.val <= 100`.
- Each input chain is sorted in nondecreasing order.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A sorted list's head is its smallest remaining node. The smaller of the two heads must come next in a merged order, and a remaining suffix is already sorted.

### 2.2 Pattern Recognition

The lists are sorted and the task explicitly asks for splicing. Two current heads and an output tail are enough to materialize the merge in order.

### 2.3 Optimal Strategy

Use a dummy head to unify the first and later links. Repeatedly attach the smaller head, advance only its source cursor, then attach whichever remaining suffix exists.

### 2.4 Why This Approach?

Relinking avoids copying input nodes. An iterative loop avoids call-stack growth and attaches a leftover nonempty list in constant time.

## 3. Interview Explanation

Both input lists are already sorted, so the next node in the output must be one of the two current heads. I'll keep a tail pointer starting at a dummy node. Each time I pick the smaller head, link it after the tail, advance the source pointer, and move the tail to that node. If the values tie, either node can go first. Once one list runs out, the remaining chain from the other list is already sorted, and every value there is at least the last one I placed. I can attach that suffix with one pointer update. I return the node after the dummy and use constant additional space.

## 4. Step-by-Step Algorithm

1. Create a dummy node and point the output tail at it.
2. While both heads exist, compare their values and attach the smaller node. In a tie choose the first node.
3. Advance the chosen list cursor, then advance the output tail.
4. Attach the nonempty remainder, or null if both inputs are exhausted.
5. Return the node after the dummy.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode mergeTwoLists(ListNode list1, ListNode list2) {
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        while (list1 != null && list2 != null) {
            if (list1.val <= list2.val) {
                tail.next = list1;
                list1 = list1.next;
            } else {
                tail.next = list2;
                list2 = list2.next;
            }
            tail = tail.next;
        }
        tail.next = list1 != null ? list1 : list2;
        return dummy.next;
    }
}
```

### Code Explanation

Saving the next unread node by advancing the selected cursor before the next append preserves its source chain. The output prefix is defined through `tail`; links beyond it are allowed to be rewritten.

## 6. Detailed Dry Run

### 6.1 Input

`list1 = [1,4,6]`, `list2 = [1,2,7,8]`.

### 6.2 Initial State

First and second heads are both 1, tail points to the dummy.

```mermaid
flowchart LR
    D["Dummy"] --> A["First 1, selected tail"]
    L["First cursor"] --> B["4"] --> C["6"]
    A -. "old link until next append" .-> B
    R["Second cursor"] --> E["Second 1"] --> F["2"] --> G["7"] --> H["8"]
```

### 6.3 Execution Trace

| First head | Second head | Selected | Output prefix through tail |
| --- | --- | --- | --- |
| 1 | 1 | First 1 on tie | `[1]` |
| 4 | 1 | Second 1 | `[1,1]` |
| 4 | 2 | Second 2 | `[1,1,2]` |
| 4 | 7 | First 4 | `[1,1,2,4]` |
| 6 | 7 | First 6 | `[1,1,2,4,6]` |
| null | 7 | Attach second suffix | `[1,1,2,4,6,7,8]` |

### 6.4 Final State and Output

The dummy's next points to the merged chain `[1,1,2,4,6,7,8]`.

## 7. Correctness Reasoning

Conceptually the output prefix contains every consumed node in sorted order and each unconsumed node is at least the last emitted value. Initially the prefix is empty. Each sorted source head is minimal in its remaining chain, so choosing the smaller head preserves both properties and advances that chain. On exhaustion, the other suffix is internally sorted and no smaller than the prefix's last value. Linking it uses each original node exactly once and completes the merge.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both empty | `[], []` | `[]` | Dummy next remains null. |
| One empty | `[], [0]` | `[0]` | Attaches the original second head directly. |
| Equal runs | `[1,1], [1]` | `[1,1,1]` | Retains all three positions. |
| Long suffix | `[1], [2,3,4]` | `[1,2,3,4]` | No further comparisons are needed once the first chain ends. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Sorted source chains and explicit node reuse call for comparing their heads and rewiring one tail link per step.

### 9.2 Problem-Solving Mental Model

Ask where the smallest unprocessed node can be, and advance only the cursor that supplied it.

### 9.3 Key Insight to Remember

The next result comes from a current head, and a lone suffix can be attached whole.

### 9.4 Common Mistakes and Pitfalls

Advancing both cursors after a selection loses nodes. Returning the dummy inserts a value that never belonged to either input.

### 9.5 Interviewer Expectations

Demonstrate consistent pointer order and explain both null handling and tail maintenance.

### 9.6 Pattern Transfer

LeetCode 23 — Merge k Sorted Lists repeats this merge across balanced rounds, keeping the same sorted-prefix invariant inside each pair.

### 9.7 Memory Hook

Pick a head, advance one source, then attach the rest.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m + n) worst case.** Comparisons advance one source node of the lists of lengths m and n, and appending the remaining suffix is constant time.

### 10.2 Space Complexity

**O(1) auxiliary.** Two cursors, a tail and one dummy node are sufficient. **O(1) additional output.** The merged chain uses existing nodes and returns one head.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m + n) worst case | Comparisons advance one source node of the lists of lengths m and n, and appending the remaining suffix is constant time. |
| Auxiliary Space | O(1) | Two cursors, a tail and one dummy node are sufficient. |
| Output Space | O(1) additional | The merged chain uses existing nodes and returns one head. |

## 11. Quick Revision Notes

- Pattern and state — iterative two-list merge with a dummy head and tail.
- Invariant — the consumed output prefix is sorted and complete.
- Boundary — when one cursor is null, append the other cursor as a suffix.
- Pitfall — return `dummy.next`.
- Time O(m + n) worst case. Auxiliary space O(1).
- Pick a head, advance one source, then attach the rest.

## 12. References

- [LeetCode 21 — Merge Two Sorted Lists](https://leetcode.com/problems/merge-two-sorted-lists/description/)
