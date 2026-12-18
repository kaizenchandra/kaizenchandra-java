# LeetCode 739 — Daily Temperatures

## 1. Problem Statement

For every day, return the number of days until the next day with a strictly warmer temperature. If no warmer day comes later, return zero for that position. Preserve the temperature array and output in day order.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 739 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Reverse scan; output-backed jump links |
| Data Structures | Temperature array and result array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/daily-temperatures/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[73,74,75,71,69,72,76,73]` | `[1,1,4,2,1,1,0,0]` | The second 73 never gets a later warmer day. |
| `[70,70,71]` | `[2,1,0]` | Equal temperatures are not warmer. |

### Constraints

- The array length is 1 through 100,000. Temperatures lie between 30 and 100.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If the immediate next day is too cool, skip to its next warmer day. Every skipped day is at most as warm as the probe, so none can answer the current day's stricter requirement.

### 2.2 Pattern Recognition

“Next strictly greater” suggests a monotone stack. Scanning backward lets already-computed answers link the surviving stack candidates together.

### 2.3 Optimal Strategy

Scan from the right. Start each probe at the next day and follow its stored jump while it is not warmer. A zero jump ends the candidate chain. Write the distance to the first warmer probe.

### 2.4 Why This Approach?

The chain implicitly stores the information normally held by a monotone stack, using only the required result slots. Skipping a candidate corresponds to permanently popping it from the active chain.

## 3. Interview Explanation

I’ll work backward so every later day already knows its next warmer day. For today, I first inspect tomorrow. If tomorrow is warmer, I’m done. If it isn’t, every day before tomorrow’s next warmer day is at most tomorrow’s temperature, so those skipped days can’t help today either. I’ll jump directly to the recorded next warmer day and repeat. If the probe has no warmer successor, I leave today’s answer as zero. This behaves like popping a right-to-left monotone stack, except that the result array already stores the links between candidates. Each popped candidate is bypassed for future days, so total work is linear and extra space beyond the result is constant.

## 4. Step-by-Step Algorithm

1. Allocate a zero-filled result array. The final day needs no search.
2. Visit earlier days in descending index order and set the first probe one position ahead.
3. While the probe is in range and no warmer than the current day, jump by its stored answer. If that answer is zero, mark the probe out of bounds and stop.
4. When a warmer probe is found, store its distance from the current day. Return all offsets.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] dailyTemperatures(int[] temperatures) {
        int n = temperatures.length;
        int[] wait = new int[n];
        for (int day = n - 2; day >= 0; day--) {
            int probe = day + 1;
            while (probe < n && temperatures[probe] <= temperatures[day]) {
                if (wait[probe] == 0) {
                    probe = n;
                    break;
                }
                probe += wait[probe];
            }
            if (probe < n) {
                wait[day] = probe - day;
            }
        }
        return wait;
    }
}
```

### Code Explanation

Offsets are positive when they name a real successor. The out-of-range marker avoids indexing after the active candidate chain ends.

## 6. Detailed Dry Run

### 6.1 Input

`temperatures=[73,74,75,71,69,72,76,73]`.

### 6.2 Initial State

All answers zero. Index 7 already has its final answer.

### 6.3 Execution Trace

| Current day | Probes by index | Chosen future index | Stored distance |
| --- | --- | --- | --- |
| 6 | 7 ends chain | None | 0 |
| 5 | 6 | 6 | 1 |
| 4 | 5 | 5 | 1 |
| 3 | 4→5 | 5 | 2 |
| 2 | 3→5→6 | 6 | 4 |
| 1 | 2 | 2 | 1 |
| 0 | 1 | 1 | 1 |

### 6.4 Final State and Output

Return `[1,1,4,2,1,1,0,0]`.

## 7. Correctness Reasoning

By backward induction, all stored later jumps name the first strictly warmer day, or zero when no such day exists. If a probe is no warmer than the current day, every day before its jump target is at most the probe's temperature and cannot qualify. A zero jump then rules out the entire remaining suffix. Otherwise the first qualifying probe is the earliest possible warmer day. For the work bound, view these links as a conceptual right-to-left monotone stack: the previous day's index is its top, probe jumps pop no-warmer candidates, and setting the current answer links the new top to the first surviving candidate. Each index is pushed once and popped at most once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single day | `[70]` | `[0]` | No future observation. |
| All equal | `[70,70,70]` | `[0,0,0]` | Strict comparison. |
| Strictly increasing | `[50,60,70]` | `[1,1,0]` | Immediate warmer probes. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The task asks for the first future value strictly greater, and later answers can be reused.

### 9.2 Problem-Solving Mental Model

When a probe cannot answer, ask what its already-computed successor says about the days before that successor.

### 9.3 Key Insight to Remember

A next-warmer link skips only days that cannot beat the probe, so they cannot beat a hotter current day either.

### 9.4 Common Mistakes and Pitfalls

Stopping at equal temperatures violates strictness. Jumping by a zero distance causes an infinite loop.

### 9.5 Interviewer Expectations

Prove safe jumps and justify amortized linear work by relating links to stack pops.

### 9.6 Pattern Transfer

LeetCode 503 — Next Greater Element II extends the same dominated-candidate idea to a circular scan.

### 9.7 Memory Hook

Follow the next warmer links until today's temperature is beaten.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each reverse iteration adds one conceptual stack entry and every jump removes an entry from its monotone candidate chain. An index can be removed at most once.

### 10.2 Space Complexity

**O(1) auxiliary.** Reuse the result's jump offsets instead of storing a separate stack. **Θ(n) output.** Return one waiting time per day.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each reverse iteration adds one conceptual stack entry and every jump removes an entry from its monotone candidate chain. An index can be removed at most once. |
| Auxiliary Space | O(1) | Reuse the result's jump offsets instead of storing a separate stack. |
| Output Space | Θ(n) | Return one waiting time per day. |

## 11. Quick Revision Notes

- Pattern and state — implicit monotone stack in the result array.
- Invariant — later offsets are accurate and connect live candidates.
- Boundary — zero marks the end of a chain.
- Pitfall — skip equal temperatures.
- Time Θ(n) worst case. Auxiliary space O(1).
- Follow the next warmer links until today's temperature is beaten.

## 12. References

- [LeetCode 739 — Daily Temperatures](https://leetcode.com/problems/daily-temperatures/description/)
