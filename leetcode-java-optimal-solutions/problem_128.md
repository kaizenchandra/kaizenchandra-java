# LeetCode 128 — Longest Consecutive Sequence

## 1. Problem Statement

Given an unsorted integer array, return the length of the longest run of distinct consecutive integer values present anywhere in it. Input positions and repeated occurrences do not affect a run. The problem requires linear time and the solution preserves the array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 128 |
| Difficulty | Medium |
| Primary Pattern | Hashing |
| Supporting Patterns | Sequence-start detection |
| Data Structures | HashSet |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-consecutive-sequence/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[100,4,200,1,3,2]` | `4` | Values 1 through 4 are all present. |
| `[]` | `0` | There is no sequence. |

### Constraints

- `0 <= nums.length <= 100,000`.
- Each value lies in `[-10^9,10^9]`; adding or subtracting one safely fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A maximal run has exactly one first value: the value whose predecessor is missing. Counting forward only from these values makes the walks disjoint.

### 2.2 Pattern Recognition

Values can be out of order, but candidate neighbors have exact values `x ± 1`. Membership checks and deduplication are the main needs.

### 2.3 Optimal Strategy

Insert distinct inputs into a set. For each set member, skip the forward scan if its predecessor is present. Otherwise walk successive values until the first gap.

### 2.4 Why This Approach?

The nested loop is linear in aggregate because successful expansions belong to disjoint runs. Repeated input values are removed before scanning starts.

## 3. Interview Explanation

Even though the array is unsorted, I can ask whether a particular value exists in constant expected time using a set. The important part is deciding where a walk should begin. If a value's predecessor is present, then that value belongs to a run starting earlier, so I skip it. Otherwise I count how many consecutive values I can find from that start. The runs these walks cover are disjoint. That means every distinct value gets walked through at most once, even though there is a loop inside the set iteration. Building and scanning the set takes expected linear time in the input size and space proportional to the distinct values.

## 4. Step-by-Step Algorithm

1. Insert all input values into a set and initialize best length to zero.
2. For each set member, skip it if the set contains its predecessor.
3. Otherwise increase the endpoint from that start while its next value exists.
4. Compare the endpoint minus the start plus one with the current best, then return the maximum after the scan.

## 5. Optimal Java Solution

```java
import java.util.HashSet;
import java.util.Set;

class Solution {
    public int longestConsecutive(int[] nums) {
        Set<Integer> values = new HashSet<>();
        for (int value : nums) {
            values.add(value);
        }

        int best = 0;
        for (int start : values) {
            if (values.contains(start - 1)) {
                continue;
            }
            int end = start;
            while (values.contains(end + 1)) {
                end++;
            }
            best = Math.max(best, end - start + 1);
        }
        return best;
    }
}
```

### Code Explanation

Iteration runs over the distinct set to avoid restarting a long sequence at duplicate copies of its minimum. Both endpoint arithmetic and run lengths stay within int.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [8,2,3,1,2,9]`.

### 6.2 Initial State

Set `{1,2,3,8,9}`, best 0. Hash iteration can vary. The trace lists one representative visit order.

### 6.3 Execution Trace

| Value | Predecessor present | Walk | Best after |
| --- | --- | --- | --- |
| 1 | No | 1 → 2 → 3, stop at missing 4 | 3 |
| 2 | Yes | Skip | 3 |
| 3 | Yes | Skip | 3 |
| 8 | No | 8 → 9, stop at missing 10 | 3 |
| 9 | Yes | Skip | 3 |

### 6.4 Final State and Output

The longest run spans 1 through 3, so return 3.

## 7. Correctness Reasoning

Every finite maximal run in the set has one minimum with no predecessor. For that minimum the loop advances through every element of the run and stops at its missing successor. No other member of the same run can initiate a walk because its predecessor is present. The algorithm computes the length of every maximal run exactly once, making the largest length correct.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `0` | The initialized best is correct. |
| Duplicates | `[1,0,1,2]` | `3` | Occurrence count is irrelevant. |
| Negative run | `[-3,-1,-2,5]` | `3` | Supports negative predecessor and successor values. |
| Far apart | `[-1000000000,1000000000]` | `1` | Large gaps do not trigger scanning through missing values. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Consecutive integer values and an expected linear-time requirement motivate exact neighbor lookup.

### 9.2 Problem-Solving Mental Model

Pick a single canonical start for each run before performing any expansion.

### 9.3 Key Insight to Remember

A missing predecessor identifies the unique place where a forward walk is needed.

### 9.4 Common Mistakes and Pitfalls

Walking from every value makes a long run quadratic. Iterating raw occurrences can start the same run repeatedly.

### 9.5 Interviewer Expectations

Bound the total inner-loop work across all starts and explain the expected hashing cost.

### 9.6 Pattern Transfer

The same start-marker idea applies to maximal chains under any fixed successor relation whose components are paths.

### 9.7 Memory Hook

Walk forward only when there is no step back.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Expected O(n).** Insert n values and iterate over u distinct values. Across all run walks, each distinct number is examined at most once beyond its start. Hash operations assume good dispersion, and growth is amortized.

### 10.2 Space Complexity

**O(u) auxiliary.** Store u distinct numbers in the set. **O(1) output.** The answer is a length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Expected O(n) | Insert n values and iterate over u distinct values. Across all run walks, each distinct number is examined at most once beyond its start. Hash operations assume good dispersion, and growth is amortized. |
| Auxiliary Space | O(u) | Store u distinct numbers in the set. |
| Output Space | O(1) | The answer is a length. |

## 11. Quick Revision Notes

- Pattern and state — a set test for the beginning of each run.
- Invariant — only maximal-run starts trigger walks.
- Boundary — the empty set gives length zero.
- Pitfall — deduplicate before iterating candidate starts.
- Time Expected O(n). Auxiliary space O(u).
- Walk forward only when there is no step back.

## 12. References

- [LeetCode 128 — Longest Consecutive Sequence](https://leetcode.com/problems/longest-consecutive-sequence/description/)
