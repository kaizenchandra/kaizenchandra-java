# LeetCode 525 — Contiguous Array

## 1. Problem Statement

Return the longest contiguous subarray with equal numbers of 0 and 1. Return zero if no nonempty interval qualifies. The original binary array remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 525 |
| Difficulty | Medium |
| Primary Pattern | Prefix Sum |
| Supporting Patterns | Balance, direct addressing |
| Data Structures | Earliest-position array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/contiguous-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[0,1]` | `2` | Both values make a balanced interval. |
| `[0,1,0]` | `2` | Either of the two adjacent mixed pairs qualifies. |

### Constraints

- `1 ≤ nums.length ≤ 100,000` and every value is 0 or 1. Prefix imbalance lies between −n and n.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Treat 0 as −1 and 1 as +1. A subarray is balanced exactly when its endpoint prefix balances are equal.

### 2.2 Pattern Recognition

An equality of two counts in a contiguous interval becomes a zero difference of prefixes. The earliest occurrence maximizes the length for each current endpoint.

### 2.3 Optimal Strategy

Use a table of earliest prefix lengths keyed by balance plus n. Seed zero balance at prefix length zero. For repeated balance, compare the current distance with the best.

### 2.4 Why This Approach?

The balance domain permits deterministic direct lookups without hashing. Keeping only the earliest index never loses a longer candidate.

## 3. Interview Explanation

I would carry a balance that increases for each 1 and decreases for each 0. For any interval, the difference between its ending and starting prefix balances tells me whether it has equally many of the two values. If the balances match, that difference is zero. I store the earliest prefix position at which each balance occurs. When I see it again, the earliest occurrence yields the longest balanced interval ending here. I seed balance zero at prefix length zero so intervals starting at the first index are considered. Balance is between minus n and n, so an offset array supports constant-time lookups. After one scan and array initialization the time is O(n), and the stored earliest positions take O(n) space.

## 4. Step-by-Step Algorithm

1. Allocate an earliest-position table for balances −n through n. Fill it with −1 and store position zero at balance zero.
2. Scan values, changing balance by −1 for zero and +1 for one.
3. At each prefix, record its position if this balance is new. Otherwise maximize the length difference from the earliest position.
4. Return the maximum length.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int findMaxLength(int[] nums) {
        int n = nums.length;
        int[] earliest = new int[2 * n + 1];
        Arrays.fill(earliest, -1);
        earliest[n] = 0;
        int balance = 0;
        int best = 0;
        for (int i = 0; i < n; i++) {
            balance += nums[i] == 0 ? -1 : 1;
            int slot = balance + n;
            if (earliest[slot] == -1) {
                earliest[slot] = i + 1;
            } else {
                best = Math.max(best, i + 1 - earliest[slot]);
            }
        }
        return best;
    }
}
```

### Code Explanation

The offset `balance + nums.length` brings negative keys into the array. A prefix length equals the number of values consumed.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[0,1,0,0,1,1,0]`.

### 6.2 Initial State

Balance zero was seen at prefix position zero. Best is zero.

### 6.3 Execution Trace

| Prefix length | Added | Balance | First position | Best |
| --- | --- | --- | --- | --- |
| 1 | 0 | −1 | 1, new | 0 |
| 2 | 1 | 0 | 0 | 2 |
| 3 | 0 | −1 | 1 | 2 |
| 4 | 0 | −2 | 4, new | 2 |
| 5 | 1 | −1 | 1 | 4 |
| 6 | 1 | 0 | 0 | 6 |
| 7 | 0 | −1 | 1 | 6 |

### 6.4 Final State and Output

Return 6, for example the prefix ending at index 5.

## 7. Correctness Reasoning

Equal prefix balances imply equal counts of each bit in the intervening interval, and any balanced interval has this equality. For each end position the earliest equal balance gives the longest such interval, so taking a maximum across all prefixes yields the global optimum. The empty prefix covers intervals beginning at index zero.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One value | `[1]` | `0` | No equal counts. |
| All zeros | `[0,0,0]` | `0` | Every balance is new. |
| Full balanced | `[0,0,1,1]` | `4` | Match the empty prefix. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Equal counts on a contiguous span become equal signed prefix differences.

### 9.2 Problem-Solving Mental Model

Convert the condition into a repeated state and preserve the first index that has that state.

### 9.3 Key Insight to Remember

The longest balanced interval ending here starts at the earliest equal balance.

### 9.4 Common Mistakes and Pitfalls

Seed the empty prefix, keep the first position, and use a signed balance offset.

### 9.5 Interviewer Expectations

Derive the prefix difference and prove why storing a newer occurrence cannot help maximize length.

### 9.6 Pattern Transfer

Continuous Subarray Sum (523) also stores earliest positions of a prefix state, using modular residues.

### 9.7 Memory Hook

Treat zero as minus one and reuse the earliest equal balance.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Initialize 2n+1 slots and then inspect each of n input values once.

### 10.2 Space Complexity

**O(n) auxiliary.** The offset table represents balances from −n to n. **O(1) output.** Return the best length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Initialize 2n+1 slots and then inspect each of n input values once. |
| Auxiliary Space | O(n) | The offset table represents balances from −n to n. |
| Output Space | O(1) | Return the best length. |

## 11. Quick Revision Notes

- Pattern: prefix balance with earliest positions.
- Zero contributes −1, one contributes +1.
- Seed balance zero at prefix 0.
- Bounds: O(n) time and O(n) space.
- Hook: equal balances bracket the answer.
- Time O(n). Auxiliary space O(n).
- Treat zero as minus one and reuse the earliest equal balance.

## 12. References

- [LeetCode 525 — Contiguous Array](https://leetcode.com/problems/contiguous-array/description/)
