# LeetCode 23 — Merge k Sorted Lists

## 1. Problem Statement

Merge an array of sorted singly linked lists into one nondecreasing list that contains all node values, including duplicates. The input array or individual lists can be empty. This implementation reuses and relinks the nodes and replaces entries in the head array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 23 |
| Difficulty | Hard |
| Primary Pattern | Divide and Conquer |
| Supporting Patterns | Bottom-up pairwise merging |
| Data Structures | Array of singly linked list heads |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/merge-k-sorted-lists/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,4,5],[1,3,4],[2,6]]` | `[1,1,2,3,4,4,5,6]` | All nodes are represented in sorted order. |
| `[]` | `[]` | No heads means no result nodes. |

### Constraints

- `k == lists.length` and `0 <= k <= 10,000`.
- Each list contains 0 through 500 nodes and is sorted in nondecreasing order.
- Values lie in `[-10,000,10,000]` and at most `10,000` nodes appear in total.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Two sorted lists can be merged in one pass. Pairing them by rounds keeps any node from being merged into a growing partial result one list at a time.

### 2.2 Pattern Recognition

Many sorted, forward-only inputs imply sorted merging. Independent balanced merges avoid repeatedly traversing an almost complete result, and the head array itself can hold the next round.

### 2.3 Optimal Strategy

Compact nonempty heads in order. Merge adjacent pairs bottom-up into the front of the same array. Carry an unpaired final head into the next round until there is only one head.

### 2.4 Why This Approach?

Balanced rounds limit the number of passes over all nodes. In-place compaction and relinking avoid a priority queue, recursion stack, and replacement nodes.

## 3. Interview Explanation

I already know how to merge two sorted lists by taking the smaller head repeatedly. With many lists, I want to avoid merging each new list into one ever-growing chain. I'll pair adjacent lists, merge each pair, and pair the resulting lists again in the next round. An odd final list moves forward unchanged. I first compact away empty heads and store each round in the front of the original array, so each write replaces only a head that has already been read. Each merge relinks nodes and appends the remaining suffix when one input runs out. With N nodes and r nonempty lists, there are logarithmically many rounds and the initial scan costs O(k). Extra storage is constant.

## 4. Step-by-Step Algorithm

1. Compact the non-null heads into the front of `lists`; return null if there are none.
2. Allocate one reusable dummy node and initialize the active head count.
3. For each round, merge consecutive active pairs into the next position in the front of `lists`. Copy an unpaired head across unchanged.
4. In a pairwise merge, attach the smaller current node, advance its input and the tail, and append the remaining suffix when one head is null.
5. Replace the active count with the number of round outputs and repeat until it is one. Return `lists[0]`.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode mergeKLists(ListNode[] lists) {
        int active = 0;
        for (ListNode head : lists) {
            if (head != null) {
                lists[active++] = head;
            }
        }
        if (active == 0) {
            return null;
        }

        ListNode dummy = new ListNode(0);
        while (active > 1) {
            int merged = 0;
            for (int i = 0; i < active; i += 2) {
                ListNode first = lists[i];
                ListNode head = i + 1 < active
                    ? mergePair(first, lists[i + 1], dummy)
                    : first;
                lists[merged++] = head;
            }
            active = merged;
        }
        return lists[0];
    }

    private ListNode mergePair(ListNode first, ListNode second, ListNode dummy) {
        ListNode tail = dummy;
        while (first != null && second != null) {
            if (first.val <= second.val) {
                tail.next = first;
                first = first.next;
            } else {
                tail.next = second;
                second = second.next;
            }
            tail = tail.next;
        }
        tail.next = first != null ? first : second;
        return dummy.next;
    }
}
```

### Code Explanation

The output write index grows by one after reading one or two positions, keeping it behind unread heads. Every merge overwrites the dummy's next link before using its result. The tie comparison chooses the first list's node.

## 6. Detailed Dry Run

### 6.1 Input

`lists = [[1,4,5],[1,3,4],[],[2,6]]`.

### 6.2 Initial State

After compaction the active prefix is `[[1,4,5],[1,3,4],[2,6]]`, with active count 3.

```mermaid
flowchart LR
    A["1 → 4 → 5"] --> M["1 → 1 → 3 → 4 → 4 → 5"]
    B["1 → 3 → 4"] --> M
    C["2 → 6"] --> N["Carry 2 → 6 forward"]
    M --> O["1 → 1 → 2 → 3 → 4 → 4 → 5 → 6"]
    N --> O
```

### 6.3 Execution Trace

| Round and pair | Heads selected in order | Suffix attached or carried | Output head position |
| --- | --- | --- | --- |
| 1, inputs 0 and 1 | 1 first, 1 second, 3 second, 4 first, 4 second | `[5]` | 0 holds `[1,1,3,4,4,5]`. |
| 1, input 2 | — | `[2,6]` carried | 1 holds `[2,6]`. |
| 2, inputs 0 and 1 | 1 first, 1 first, 2 second, 3 first, 4 first, 4 first, 5 first | `[6]` | 0 holds `[1,1,2,3,4,4,5,6]`. |

### 6.4 Final State and Output

The active count is 1. Its chain contains every input node exactly once, in sorted order.

## 7. Correctness Reasoning

Inside a two-list merge, each head is a minimum of its remaining chain, so choosing the smaller makes it the next global minimum. Appending the final suffix preserves order and uses every remaining node. At round boundaries the active chains partition the original nodes, each in order. Pairwise merges preserve that partition and order, and unmatched chains are copied unchanged. The active count decreases to one, yielding the complete sorted chain.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty container | `[]` | `[]` | No active heads. |
| Only null chains | `[[],[]]` | `[]` | Empty entries are all compacted away. |
| Odd count | `[[3],[1],[2]]` | `[1,2,3]` | An unpaired head survives a round. |
| Duplicates | `[[1,1],[1]]` | `[1,1,1]` | Preserve every node. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The task is a multiway merge of forward-only sorted chains, with no requirement to preserve node identities in their original lists.

### 9.2 Problem-Solving Mental Model

Ask how to bound the number of times a node can participate in an intermediate merge.

### 9.3 Key Insight to Remember

Every round roughly halves the number of chains, so each node is visited in at most logarithmically many rounds.

### 9.4 Common Mistakes and Pitfalls

Dropping an odd last list loses its nodes. Advancing the output index without first reading the source pair can overwrite an upcoming input head.

### 9.5 Interviewer Expectations

Connect the two-list proof to the round invariant, and distinguish the input head count from the number of actual nodes.

### 9.6 Pattern Transfer

LeetCode 21 — Merge Two Sorted Lists is the two-way merge primitive. Bottom-up merge sort uses the same doubling of sorted runs.

### 9.7 Memory Hook

Merge neighbors in rounds until one chain remains.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(k + N log(r + 1)) worst case.** Scan k head entries. At most ceil(log₂ r) merge rounds process at most N nodes each, with r the number of nonempty lists.

### 10.2 Space Complexity

**O(1) auxiliary.** The head array itself stores each round and one reusable dummy serves all merges. **O(1) additional output.** The merged chain reuses the N input nodes and returns one head.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(k + N log(r + 1)) worst case | Scan k head entries. At most ceil(log₂ r) merge rounds process at most N nodes each, with r the number of nonempty lists. |
| Auxiliary Space | O(1) | The head array itself stores each round and one reusable dummy serves all merges. |
| Output Space | O(1) additional | The merged chain reuses the N input nodes and returns one head. |

## 11. Quick Revision Notes

- Pattern and state — bottom-up merge with an active prefix of heads.
- Invariant — active chains are sorted and partition the input nodes.
- Boundary — carry an unpaired final chain forward.
- Pitfall — compact and write only over consumed entries.
- Time O(k + N log(r + 1)) worst case. Auxiliary space O(1).
- Merge neighbors in rounds until one chain remains.

## 12. References

- [LeetCode 23 — Merge k Sorted Lists](https://leetcode.com/problems/merge-k-sorted-lists/description/)
