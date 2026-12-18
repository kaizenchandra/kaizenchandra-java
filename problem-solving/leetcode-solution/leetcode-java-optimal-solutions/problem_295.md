# LeetCode 295 — Find Median from Data Stream

## 1. Problem Statement

Implement `MedianFinder` for a stream of integers. Its constructor creates an empty stream, `addNum(num)` inserts one occurrence, and `findMedian()` returns the middle value for an odd count or the mean of the two central values for an even count. Queries occur only after an insertion.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 295 |
| Difficulty | Hard |
| Primary Pattern | Heap and Priority Queue |
| Supporting Patterns | Balanced partition; Data Structure Design |
| Data Structures | Max-heap and min-heap |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-median-from-data-stream/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `addNum(1), addNum(2), findMedian(), addNum(3), findMedian()` | `null,null,1.5,null,2.0` | Both median formulas are exercised. |
| `addNum(-3), addNum(-2), findMedian()` | `null,null,-2.5` | The even median can be fractional and negative. |

### Constraints

- `-10^5 <= num <= 10^5`; at most 50,000 insertions and queries combined.
- At least one number exists before each query. Duplicate values count separately.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The median only needs access to the greatest value of the lower half and the smallest of the upper half. Heaps expose those boundaries and rebalance after each insertion.

### 2.2 Pattern Recognition

This is an online order statistic with frequent interleaved updates and queries. Maintaining a partition avoids repeatedly sorting all prior values.

### 2.3 Optimal Strategy

Route values to a max-heap for the lower part or a min-heap for the upper part. Restore sizes so that lower has either the same count as upper or one extra. Read one or both roots.

### 2.4 Why This Approach?

The design gives constant-time median reads and logarithmic heap work for updates over the complete permitted value domain.

## 3. Interview Explanation

I'll maintain the smaller half of the numbers in a max-heap and the larger half in a min-heap. That makes the two values nearest the dividing point available at their roots. On insert I compare with the root of the lower heap to decide which side it belongs to. Then I rebalance by moving one boundary value if needed, so the lower heap has the same size as the upper one or one extra. When the size is odd, the extra value in the lower half is the median, and when the sizes agree, I average the two roots. Each update has a constant number of heap operations, and a query simply reads the roots.

## 4. Step-by-Step Algorithm

1. Initialize the lower heap with a reverse-order comparator and the upper heap with natural ordering.
2. Insert a new value in lower when it is empty or the value is at most its root. Otherwise insert in upper.
3. If lower is smaller, move the root of upper into lower. If lower exceeds upper by more than one, move the lower root into upper.
4. For an odd size return the lower root. Otherwise widen one root, add them, and divide by 2.0.

## 5. Optimal Java Solution

```java
import java.util.Comparator;
import java.util.PriorityQueue;

class MedianFinder {
    private final PriorityQueue<Integer> lower = new PriorityQueue<>(Comparator.reverseOrder());
    private final PriorityQueue<Integer> upper = new PriorityQueue<>();

    public MedianFinder() {
    }

    public void addNum(int num) {
        if (lower.isEmpty() || num <= lower.peek()) {
            lower.add(num);
        } else {
            upper.add(num);
        }

        if (lower.size() < upper.size()) {
            lower.add(upper.remove());
        } else if (lower.size() > upper.size() + 1) {
            upper.add(lower.remove());
        }
    }

    public double findMedian() {
        if (lower.size() > upper.size()) {
            return lower.peek();
        }
        return ((long) lower.peek() + upper.peek()) / 2.0;
    }
}
```

### Code Explanation

The safe comparator avoids subtraction. Widening the sum makes the average robust and division by a double preserves half units. Queries leave both heaps unchanged.

## 6. Detailed Dry Run

### 6.1 Input

`addNum(5), addNum(1), addNum(9), addNum(4)`, with a query after each input.

### 6.2 Initial State

Both heaps empty. The trace shows their contents in order of priority, rather than internal array order.

```mermaid
flowchart LR
    L["Lower max-heap: 4, 1"] --- R["Upper min-heap: 5, 9"]
    L --> M["Median: (4 + 5) / 2"]
    R --> M
```

### 6.3 Execution Trace

| Number | Insertion and movement | Lower (largest first) | Upper (smallest first) | Median |
| --- | --- | --- | --- | --- |
| 5 | Add to lower | `[5]` | `[]` | 5.0 |
| 1 | Add lower, move 5 to upper | `[1]` | `[5]` | 3.0 |
| 9 | Add upper, move 5 to lower | `[5,1]` | `[9]` | 5.0 |
| 4 | Add lower, move 5 to upper | `[4,1]` | `[5,9]` | 4.5 |

### 6.4 Final State and Output

The final median is 4.5. The heaps expose the middle values 4 and 5.

## 7. Correctness Reasoning

The partition invariant says every lower value is at most every upper value. The insertion test preserves it. Moving the lower maximum to the upper part or the upper minimum to the lower part preserves it as well. The size difference before an insertion is 0 or 1 favoring lower, so after one insertion a single move, when needed, restores that rule. With balanced sizes, the median lies at the lower root or between both roots exactly as the query computes.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| First value | `addNum(2), findMedian()` | `2.0` | Upper heap may be empty. |
| All equal | Insert `[7,7,7]` | `7.0` | Repeats are separate occurrences. |
| Negative fractional | Insert `[-3,-2]` | `-2.5` | Averaging preserves halves. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Queries are online, insertions are interleaved with reads, and only the center order statistics are needed.

### 9.2 Problem-Solving Mental Model

Maintain the ordering across a split and decide which side owns an extra element.

### 9.3 Key Insight to Remember

Two heap roots are enough once both partition and count invariants hold.

### 9.4 Common Mistakes and Pitfalls

Rebalancing only sizes cannot rescue arbitrary insertion across the ordering boundary. Integer averaging truncates an even median.

### 9.5 Interviewer Expectations

State both invariants and explain the worst-case heap work versus amortized storage growth.

### 9.6 Pattern Transfer

LeetCode 4 — Median of Two Sorted Arrays also uses a balanced partition, but starts with two sorted static sequences.

### 9.7 Memory Hook

Keep the halves balanced and read their touching edges.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(1); addNum O(log n) amortized; findMedian O(1).** For n stored elements each insertion performs a constant number of heap operations. Backing array growth is amortized, and an individual insertion that resizes can cost O(n).

### 10.2 Space Complexity

**O(n) auxiliary.** The heaps store all n numbers, including duplicates. **O(1) per query output.** Return one double. Other operations return no result.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(1); addNum O(log n) amortized; findMedian O(1) | For n stored elements each insertion performs a constant number of heap operations. Backing array growth is amortized, and an individual insertion that resizes can cost O(n). |
| Auxiliary Space | O(n) | The heaps store all n numbers, including duplicates. |
| Output Space | O(1) per query | Return one double. Other operations return no result. |

## 11. Quick Revision Notes

- Pattern and state — opposite heaps split the order at the median.
- Invariant — lower values precede upper values, and lower has at most one extra element.
- Boundary — an odd count uses only the lower root.
- Pitfall — use floating-point division for even medians.
- Time Constructor O(1); addNum O(log n) amortized; findMedian O(1). Auxiliary space O(n).
- Keep the halves balanced and read their touching edges.

## 12. References

- [LeetCode 295 — Find Median from Data Stream](https://leetcode.com/problems/find-median-from-data-stream/description/)
- [Oracle Java 21 PriorityQueue documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/PriorityQueue.html)
