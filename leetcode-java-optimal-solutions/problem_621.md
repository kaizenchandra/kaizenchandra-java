# LeetCode 621 — Task Scheduler

## 1. Problem Statement

Execute one task per CPU interval or leave that interval idle. Each task is labeled with an uppercase letter. The execution order is free, but two executions of the same label must have at least n intervening intervals. Return the minimum number of intervals needed for all tasks. The input is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 621 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Frequency counting; scheduling bound |
| Data Structures | Primitive 26-slot frequency array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/task-scheduler/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["A","A","A","B","B","B"], n=2` | 8 | A,B,idle,A,B,idle,A,B is feasible. |
| `["A","A","B","B"], n=1` | 4 | Alternation fills all intervals with tasks. |

### Constraints

- There are 1 through 10,000 tasks labeled A through Z, and `0 <= n <= 100`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The most frequent letters impose the spacing constraint. If the largest count is f and t letters have that count, their final occurrences cannot all appear before slot `(f−1)(n+1)+t`.

### 2.2 Pattern Recognition

Tasks are interchangeable within a label and may be globally reordered. The maximum frequency, number of tied leaders, and total count determine whether idle slots remain necessary.

### 2.3 Optimal Strategy

Let q=n+1, f be the largest frequency and t the number of labels at f. Return `max(N,(f−1)q+t)`, where N is the number of tasks.

### 2.4 Why This Approach?

A schedule reaching the bound exists by repeatedly running up to q distinct labels of highest remaining counts. The code computes the optimal length directly rather than building that schedule.

## 3. Interview Explanation

I’ll count occurrences first because the input order doesn’t constrain the schedule. Let f be the maximum count. Copies of a most frequent label must start at least n plus one intervals apart. If several labels tie for f, their first occurrences occupy distinct slots, so the latest first occurrence among them can’t happen before slot t. Its last occurrence cannot happen before t plus f minus one gaps of length n plus one. That gives one lower bound, and the total task count gives another. These bounds are attainable by scheduling the highest remaining counts in rounds of distinct labels, which fills cooldown slots whenever there is other work available. So I only need the counts and the two bounds.

## 4. Step-by-Step Algorithm

1. Count occurrences of all labels.
2. Scan the counts to find the largest frequency and how many labels share it.
3. Calculate the spacing bound using the largest frequency, cooldown and tie count.
4. Return the larger of the spacing bound and the number of tasks.

## 5. Optimal Java Solution

```java
class Solution {
    public int leastInterval(char[] tasks, int n) {
        int[] frequency = new int[26];
        for (char task : tasks) {
            frequency[task - 'A']++;
        }

        int largest = 0;
        int leaders = 0;
        for (int count : frequency) {
            if (count > largest) {
                largest = count;
                leaders = 1;
            } else if (count == largest) {
                leaders++;
            }
        }
        int spacing = (largest - 1) * (n + 1) + leaders;
        return Math.max(tasks.length, spacing);
    }
}
```

### Code Explanation

When a new maximum is found, reset the tie count to one. Ties only matter at the final positive maximum, which exists because the input is nonempty.

## 6. Detailed Dry Run

### 6.1 Input

`tasks=[A,A,A,B,B,B,C], n=2`.

### 6.2 Initial State

Counts A=3, B=3, C=1, all others zero.

### 6.3 Execution Trace

| Stage | Value | Interpretation |
| --- | --- | --- |
| Maximum count | 3 | Two full cooldown gaps per leader. |
| Ties | 2 | The final copies of A and B need two slots. |
| Spacing bound | 8 | (3−1)·3+2. |
| Work bound | 7 | Seven tasks require seven slots. |
| Schedule witness | A B C A B idle A B | Eight intervals with sufficient spacing. |

### 6.4 Final State and Output

Return 8.

## 7. Correctness Reasoning

N is a lower bound because at most one task runs per interval. Of the t labels with f copies, the latest first occurrence is no earlier than slot t; the last occurrence of that label needs f−1 gaps of length q. For attainability, repeatedly schedule the q highest remaining distinct labels, or all remaining labels if fewer, sorting within a round by remaining count with fixed ties. Pad a nonfinal short round to q. A label used in consecutive rounds cannot move earlier in the next round: every previous predecessor was also decremented, still exists if that label survives, and still precedes it. Thus repeated labels are spaced at least q apart.

To see that the round construction attains the bound, write F=max(N,(f−1)q+t) for a remaining state. A short nonfinal round decrements every label, so f drops by one, the leaders are unchanged, and the spacing bound dominates both before and after the round. For a full nonfinal round, N drops by q. If more than q labels tie at maximum, f stays the same and t drops by q. Otherwise all maximum labels are used and f drops by one. Untouched labels with old count f−1 can then join the new leaders. If u such labels join, then every one of the q−t selected nonleaders also had f−1 copies. The original total satisfies `N ≥ tf + (q−t+u)(f−1) = q(f−1)+t+u(f−1)`. Therefore N dominates the old spacing bound, and `N−q ≥ (f−2)q+t+u` dominates the new spacing bound. If none join, t stays unchanged and the spacing bound drops by q. Thus each nonfinal round reduces F by q and the last round's time equals its remaining task count. The construction attains the stated lower bound.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No cooldown | `[A,A,B], n=0` | 3 | The work bound dominates. |
| Only one type | `[A,A,A], n=2` | 7 | Idle intervals are necessary. |
| Many ties | `[A,A,B,B,C,C], n=1` | 6 | Other tasks fill the spacing. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The order is flexible, and repetitions of the highest-frequency labels determine idle pressure.

### 9.2 Problem-Solving Mental Model

Compare total work with the minimum spacing required for the hardest labels.

### 9.3 Key Insight to Remember

Tied largest counts need multiple final slots, not just one.

### 9.4 Common Mistakes and Pitfalls

Using f gaps instead of f−1 overcounts. Returning only the spacing bound can omit other task executions.

### 9.5 Interviewer Expectations

Derive both lower bounds and explain how distinct-label rounds attain them.

### 9.6 Pattern Transfer

LeetCode 767 — Reorganize String also starts from the largest frequency to constrain placement with spacing.

### 9.7 Memory Hook

Schedule length is the larger of total work and leader spacing.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(N+A) worst case.** Count N tasks and inspect A=26 frequencies, without simulating time slots.

### 10.2 Space Complexity

**O(A) auxiliary.** Store one frequency per uppercase letter. **O(1) output.** Return the number of intervals.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(N+A) worst case | Count N tasks and inspect A=26 frequencies, without simulating time slots. |
| Auxiliary Space | O(A) | Store one frequency per uppercase letter. |
| Output Space | O(1) | Return the number of intervals. |

## 11. Quick Revision Notes

- Pattern and state — maximum frequency and number of leaders.
- Invariant — each round uses distinct labels in priority order.
- Boundary — cooldown zero reduces to the number of tasks.
- Pitfall — retain all ties at the maximum frequency.
- Time Θ(N+A) worst case. Auxiliary space O(A).
- Schedule length is the larger of total work and leader spacing.

## 12. References

- [LeetCode 621 — Task Scheduler](https://leetcode.com/problems/task-scheduler/description/)
