# LeetCode 218 — The Skyline Problem

## 1. Problem Statement

Return the skyline of buildings described by `[left,right,height]`. At any x the skyline height is the maximum height among buildings with left ≤ x < right, or zero if none cover x. Return the key points `[x,height]` in ascending x order, including the final return to ground. Consecutive points must have different heights. Preserve the inputs.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 218 |
| Difficulty | Hard |
| Primary Pattern | Sweep Line |
| Supporting Patterns | Lazy heap expiration |
| Data Structures | Max-heap of building rows |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/the-skyline-problem/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,4,3],[2,6,4],[6,7,2]]` | `[[1,3],[2,4],[6,2],[7,0]]` | The height change at x=6 is written once. |
| `[[0,2,3],[2,5,3]]` | `[[0,3],[5,0]]` | Touching equal-height buildings have no visible break. |

### Constraints

- There are 1 through 10,000 buildings, sorted by nondecreasing left coordinate. Coordinates satisfy `0 ≤ left < right ≤ 2³¹−1`; heights lie from 1 through `2³¹−1`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The height can only change at a building start or the end of a currently tallest building. Ending hidden buildings can be discarded later, when they become relevant.

### 2.2 Pattern Recognition

A skyline is a changing maximum over half-open intervals. Sorted starts make a sweep possible without assembling and sorting separate endpoint events.

### 2.3 Optimal Strategy

Maintain a heap ordered by height descending, with later right endpoints breaking ties. Sweep to the next start or current heap maximum's end, whichever is earlier. At x, add every starting building, discard every expired heap root, then emit only a changed height.

### 2.4 Why This Approach?

Hidden expired buildings do not affect the maximum, so lazy removal saves arbitrary deletion and does not require a second event structure.

## 3. Interview Explanation

I would sweep from left to right and keep the tallest active building available through a max-heap. The input starts are sorted, and I only need to stop at a new start or when the current highest building can end. When I arrive at an x position, I add all buildings starting there, then remove any heap roots whose right edge is at or before x. Hidden expired buildings can remain underneath a valid maximum because they do not affect the silhouette. If they later reach the root, I remove them then. Once all events at x are accounted for, I compare the visible height with the previous height and emit a point only if it changed. Each building is pushed and popped once, so time is O(n log n) and heap space is linear.

## 4. Step-by-Step Algorithm

1. Initialize an empty heap and next-start index zero.
2. Choose the smaller of the next unread start and the current maximum's end, using the available value if one is absent.
3. Add every building starting at x. Then remove any expired roots until the root is active or the heap is empty.
4. Emit `[x,height]` when the resulting height differs from the previous one.
5. Repeat until there are no unread starts or heap entries.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

class Solution {
    public List<List<Integer>> getSkyline(int[][] buildings) {
        PriorityQueue<int[]> tallest = new PriorityQueue<>((a, b) -> {
            int height = Integer.compare(b[2], a[2]);
            return height != 0 ? height : Integer.compare(b[1], a[1]);
        });
        List<List<Integer>> skyline = new ArrayList<>();
        int next = 0;
        int previousHeight = 0;
        while (next < buildings.length || !tallest.isEmpty()) {
            int x;
            if (tallest.isEmpty()
                    || (next < buildings.length && buildings[next][0] <= tallest.peek()[1])) {
                x = buildings[next][0];
            } else {
                x = tallest.peek()[1];
            }
            while (next < buildings.length && buildings[next][0] == x) {
                tallest.add(buildings[next++]);
            }
            while (!tallest.isEmpty() && tallest.peek()[1] <= x) {
                tallest.remove();
            }
            int height = tallest.isEmpty() ? 0 : tallest.peek()[2];
            if (height != previousHeight) {
                skyline.add(List.of(x, height));
                previousHeight = height;
            }
        }
        return skyline;
    }
}
```

### Code Explanation

Use Integer.compare rather than subtraction on endpoints and heights. Processing every addition and relevant expiration at one x before writing a point handles shared endpoints.

## 6. Detailed Dry Run

### 6.1 Input

`buildings=[[1,4,3],[2,6,4],[6,7,2]]`.

### 6.2 Initial State

Empty heap, next start index zero, previous height zero.

```mermaid
flowchart LR
    A["x=1: 3"] --> B["x=2: 4"]
    B --> C["x=6: 2 after starts and expiries"]
    C --> D["x=7: ground"]
```

### 6.3 Execution Trace

| x | Starts | Expired roots removed | Visible height | Emitted |
| --- | --- | --- | --- | --- |
| 1 | [1,4,3] | None | 3 | [1,3] |
| 2 | [2,6,4] | None | 4 | [2,4] |
| 6 | [6,7,2] | Heights 4 and 3 | 2 | [6,2] |
| 7 | None | Height 2 | 0 | [7,0] |

### 6.4 Final State and Output

Return `[[1,3],[2,4],[6,2],[7,0]]`.

## 7. Correctness Reasoning

After adding the starts at x and removing expired heap roots, any remaining root covers x and is at least as high as every other inserted building. Future starts cannot cover x. Thus the root, or zero if absent, is exactly the skyline height at x. Between processed positions there is no unread start and the visible root does not expire, so no height change is skipped during jumps over hidden ends. Emitting only differences gives precisely the required key points.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Touching equal height | `[[0,2,3],[2,5,3]]` | `[[0,3],[5,0]]` | Coalesce equal heights. |
| Shared start | `[[1,4,2],[1,3,5]]` | `[[1,5],[3,2],[4,0]]` | Add both before output. |
| Maximum endpoint | `[[0,2147483647,2147483647]]` | `[[0,2147483647],[2147483647,0]]` | No sentinel collision. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A changing maximum among overlapping half-open intervals leads to a sweep with lazy expiration.

### 9.2 Problem-Solving Mental Model

Advance only to a coordinate that could change the visible maximum.

### 9.3 Key Insight to Remember

A hidden building's expiration matters only if it becomes the heap root.

### 9.4 Common Mistakes and Pitfalls

Process starts and expiries together at each x, use right≤x as expired, and avoid redundant height points.

### 9.5 Interviewer Expectations

Explain why skipping hidden ends preserves all changes and why heap entries remain bounded.

### 9.6 Pattern Transfer

Meeting Rooms II (253) also processes overlapping intervals with a heap but tracks concurrency rather than height.

### 9.7 Memory Hook

Sweep to a start or tallest end and compare the skyline once.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(n+1)).** Each of n buildings is inserted and removed once. All sweep iterations consume a start, remove a maximum, or do both.

### 10.2 Space Complexity

**O(n) auxiliary.** The heap can contain n rows, including temporarily hidden expired entries. **O(K) output.** Return K key points.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(n+1)) | Each of n buildings is inserted and removed once. All sweep iterations consume a start, remove a maximum, or do both. |
| Auxiliary Space | O(n) | The heap can contain n rows, including temporarily hidden expired entries. |
| Output Space | O(K) | Return K key points. |

## 11. Quick Revision Notes

- Pattern is height-priority sweep with lazy expiry.
- Half-open coverage makes buildings ending at x inactive at x.
- Time O(n log(n+1)). Auxiliary space O(n).
- Sweep to a start or tallest end and compare the skyline once.

## 12. References

- [LeetCode 218 — The Skyline Problem](https://leetcode.com/problems/the-skyline-problem/description/)
