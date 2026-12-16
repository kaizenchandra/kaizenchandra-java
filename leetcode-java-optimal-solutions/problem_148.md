# LeetCode 148 — Sort List

## 1. Problem Statement

Sort the nodes of a singly linked list in nondecreasing value order and return the new head. Keep duplicates. An empty input returns null. This implementation reuses original nodes and changes their next links.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 148 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Bottom-up merge sort |
| Data Structures | Detached runs, dummy head, cursors |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sort-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[4,2,1,3]` | `[1,2,3,4]` | The existing nodes are relinked in order. |
| `[-1,5,3,4,0]` | `[-1,0,3,4,5]` | Sort both negative and positive values. |

### Constraints

- There are 0 through 50,000 nodes with values in `[−100,000,100,000]`.
- The follow-up requests O(n log n) time and constant auxiliary space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Linked nodes can be merged in linear time by rewiring. Start with singleton sorted runs and repeatedly combine adjacent runs of doubling lengths.

### 2.2 Pattern Recognition

There is no random access, while merging only needs next links. Bottom-up scheduling avoids a recursion stack and meets the memory follow-up.

### 2.3 Optimal Strategy

Count the nodes. For widths 1,2,4 and so on, detach two adjacent runs of up to that width. Save the suffix before merging, then append the smaller head until both runs are exhausted.

### 2.4 Why This Approach?

Every pass creates runs twice as long and uses only a constant number of references. Original nodes and duplicate occurrences are preserved.

## 3. Interview Explanation

I would use bottom-up merge sort. Each singleton is already sorted, so I first merge pairs of length-one runs, then pairs of length-two runs, and continue doubling until one run covers the list. I count the nodes first to know when to stop. On each pass I cut two finite runs, remember the beginning of the untouched suffix, and append the smaller current node to the output chain. The saved next references are important because rewiring should not lose either run or the suffix. The dummy node lets every merge attach through one tail pointer, even when the first value changes the head. Each pass cuts and merges linear work and there are logarithmically many passes. The sort reuses the original nodes with constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Count the original nodes and initialize a dummy pointing to head.
2. For each width starting at one and doubling below the length, reset the output tail and input cursor.
3. Detach up to width nodes as the first run, then detach a second run and save its following suffix.
4. Merge the detached runs into the output by selecting the smaller head until both are empty. Resume at the saved suffix.
5. Terminate the rebuilt list and return the dummy's next reference after the last pass.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode sortList(ListNode head) {
        int length = 0;
        for (ListNode node = head; node != null; node = node.next) {
            length++;
        }
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        for (int width = 1; width < length; width *= 2) {
            ListNode tail = dummy;
            ListNode remaining = dummy.next;
            while (remaining != null) {
                ListNode left = remaining;
                ListNode right = cut(left, width);
                remaining = cut(right, width);
                while (left != null || right != null) {
                    if (right == null || (left != null && left.val <= right.val)) {
                        tail.next = left;
                        left = left.next;
                    } else {
                        tail.next = right;
                        right = right.next;
                    }
                    tail = tail.next;
                }
            }
            tail.next = null;
        }
        return dummy.next;
    }

    private ListNode cut(ListNode first, int width) {
        if (first == null) {
            return null;
        }
        ListNode last = first;
        for (int i = 1; i < width && last.next != null; i++) {
            last = last.next;
        }
        ListNode suffix = last.next;
        last.next = null;
        return suffix;
    }
}
```

### Code Explanation

`cut` returns null when nothing follows the detached run. It clears the last link before returning the suffix. Taking equal values from the left keeps the sort stable.

## 6. Detailed Dry Run

### 6.1 Input

`[4,2,1,3,2]`.

### 6.2 Initial State

Length is five. Sorted singleton runs are 4, 2, 1, 3, 2.

```mermaid
flowchart LR
    A["Width 1: [4] [2] [1] [3] [2]"] --> B["Width 2: [2,4] [1,3] [2]"]
    B --> C["Width 4: [1,2,3,4] [2]"]
    C --> D["Sorted: [1,2,2,3,4]"]
```

### 6.3 Execution Trace

| Width | Detached runs | Merged runs in order | Full list after pass |
| --- | --- | --- | --- |
| 1 | [4]/[2], [1]/[3], [2]/[] | [2,4], [1,3], [2] | [2,4,1,3,2] |
| 2 | [2,4]/[1,3], [2]/[] | [1,2,3,4], [2] | [1,2,3,4,2] |
| 4 | [1,2,3,4]/[2] | [1,2,2,3,4] | [1,2,2,3,4] |

### 6.4 Final State and Output

Return the head of `[1,2,2,3,4]`.

## 7. Correctness Reasoning

Before width one, each run is sorted. At width w, both detached runs are sorted by the prior pass. Choosing the minimum first node at each merge step yields a sorted combined run and consumes each node once. Such pairs partition the list, including any short final run, so the next pass sees sorted runs of width 2w. Once width reaches the total size, the whole list is sorted and contains precisely the original nodes.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | No passes. |
| Single | `[5]` | `[5]` | Already sorted. |
| Odd length and duplicates | `[4,2,1,3,2]` | `[1,2,2,3,4]` | Short final run. |
| Reverse order | `[3,2,1]` | `[1,2,3]` | Moves the original tail to the front. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Strict space bound with a linked list suggests iterative merge passes instead of indexed partitioning.

### 9.2 Problem-Solving Mental Model

Treat the list as adjacent runs. Preserve the suffix pointer before merging links.

### 9.3 Key Insight to Remember

Every pass doubles the known sorted run length without creating new data nodes.

### 9.4 Common Mistakes and Pitfalls

Cut both runs, preserve the suffix, handle an empty second run, and terminate the rebuilt chain to avoid stale links.

### 9.5 Interviewer Expectations

Show that late partial runs and duplicates are preserved and that no recursion is required.

### 9.6 Pattern Transfer

Merge Two Sorted Lists (21) implements the single merge step used in every pass.

### 9.7 Memory Hook

Cut two runs, merge them, double the width.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(n+1)).** For n nodes, each doubling pass cuts and merges O(n) nodes and there are O(log n) passes. Counting the nodes adds one linear pass.

### 10.2 Space Complexity

**O(1) auxiliary.** A single dummy node and a constant number of references are used, with no recursive call stack. **O(1) output.** Return a new head reference into the reordered original nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(n+1)) | For n nodes, each doubling pass cuts and merges O(n) nodes and there are O(log n) passes. Counting the nodes adds one linear pass. |
| Auxiliary Space | O(1) | A single dummy node and a constant number of references are used, with no recursive call stack. |
| Output Space | O(1) | Return a new head reference into the reordered original nodes. |

## 11. Quick Revision Notes

- Pattern: bottom-up linked merge sort.
- Process sorted runs of size 1,2,4,...
- Save the suffix before changing links.
- Bounds: O(n log(n+1)) time and O(1) space.
- Hook: merge adjacent runs and double.
- Time O(n log(n+1)). Auxiliary space O(1).
- Cut two runs, merge them, double the width.

## 12. References

- [LeetCode 148 — Sort List](https://leetcode.com/problems/sort-list/description/)
