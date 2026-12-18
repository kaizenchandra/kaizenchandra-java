# LeetCode 523 — Continuous Subarray Sum

## 1. Problem Statement

Determine whether `nums` contains a contiguous subarray of length at least two whose sum is divisible by k. A zero sum qualifies. Return a boolean and preserve the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 523 |
| Difficulty | Medium |
| Primary Pattern | Prefix Sum |
| Supporting Patterns | Modular arithmetic, hashing |
| Data Structures | HashMap of earliest remainder positions |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/continuous-subarray-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[23,2,4,6,7], k=6` | `true` | The subarray [2,4] sums to six. |
| `nums=[23,2,6,4,7], k=13` | `false` | No qualifying interval has length at least two. |

### Constraints

- `1 ≤ nums.length ≤ 100,000`, each value lies in `[0,10⁹]`, and total array sum is at most `2³¹−1`.
- `1 ≤ k ≤ 2³¹−1`. Positive k gives well-defined, nonnegative remainders.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A subarray sum is the difference of two prefix sums. It is divisible by k exactly when both endpoints leave the same remainder.

### 2.2 Pattern Recognition

“Continuous” suggests prefix differences, and “multiple” says only modular residues matter. The length requirement makes the earliest occurrence of each residue the most informative.

### 2.3 Optimal Strategy

Store prefix position zero with remainder zero. As the prefix grows, compute its remainder and remember the first position seeing it. Return true when a repeated residue is at least two prefix positions from its first occurrence.

### 2.4 Why This Approach?

One stored position per remainder captures the greatest possible length with any current endpoint. The approach finds intervals containing zeros without a separate case.

## 3. Interview Explanation

I would express a contiguous sum as the difference of two prefix sums. That difference is divisible by k if their remainders are equal. I index prefixes by how many values they include, so an interval's length is the difference between its two prefix positions. I seed remainder zero at position zero to represent the empty prefix. For each new prefix I look up its remainder. If I have seen that remainder at least two positions earlier, I found a valid subarray. Otherwise I leave the first occurrence in the map, because replacing it with a later one could hide a longer interval. The prefix sum is safe in an int because all entries are nonnegative and the total fits. This takes expected linear time and at most one map entry per observed residue.

## 4. Step-by-Step Algorithm

1. Initialize an empty-prefix entry `0 → 0` and a prefix total of zero.
2. For each input value, add it to the total and compute the remainder modulo k.
3. Record the current prefix length only if this is the first occurrence. For an existing entry, check whether the prefix length difference is at least two.
4. Return true on a match and false after the final prefix if none qualifies.

## 5. Optimal Java Solution

```java
import java.util.HashMap;
import java.util.Map;

class Solution {
    public boolean checkSubarraySum(int[] nums, int k) {
        Map<Integer, Integer> earliest = new HashMap<>();
        earliest.put(0, 0);
        int prefixSum = 0;
        for (int i = 0; i < nums.length; i++) {
            prefixSum += nums[i];
            int length = i + 1;
            int remainder = prefixSum % k;
            Integer previous = earliest.putIfAbsent(remainder, length);
            if (previous != null && length - previous >= 2) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

`putIfAbsent` returns the older position when a residue repeats. Positions count prefix lengths, which gives a direct length difference and lets zero represent the empty prefix.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[23,2,4,6,7], k=6`.

### 6.2 Initial State

Total is 0 and the map is `{0→0}`.

### 6.3 Execution Trace

| Prefix length | Added | Total | Remainder | Earliest position and action |
| --- | --- | --- | --- | --- |
| 1 | 23 | 23 | 5 | New, store 1 |
| 2 | 2 | 25 | 1 | New, store 2 |
| 3 | 4 | 29 | 5 | Earliest 1, length 2, return true |

### 6.4 Final State and Output

Return true for the index range from 1 through 2, whose values sum to six.

## 7. Correctness Reasoning

For prefix lengths p < q, the subarray sum equals P(q)−P(p), which is divisible by k exactly when both remainders agree. Among the prior occurrences with that remainder, the smallest p maximizes q−p. The map retains exactly that p. Therefore the algorithm detects every qualifying interval at its later prefix and never accepts a nonqualifying one.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single multiple | `[6], 6` | `false` | A length-one interval fails. |
| Whole array | `[1,5], 6` | `true` | The empty prefix is required. |
| Two zeros | `[0,0], 7` | `true` | Zero is divisible by any allowed k. |
| Large k | `[214748364,0], 2147483647` | `false` | Distinct prior residue or insufficient gap. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Contiguous interval plus a divisibility condition suggests equal prefix remainders.

### 9.2 Problem-Solving Mental Model

Convert the subarray to a difference. Store the earlier endpoint that maximizes the allowed length.

### 9.3 Key Insight to Remember

Equal residues cancel. The earliest equal residue gives the longest candidate ending here.

### 9.4 Common Mistakes and Pitfalls

Seed the empty prefix, keep the first index, and insist on length at least two. The constraints exclude k zero.

### 9.5 Interviewer Expectations

Give the modular equivalence and justify both the non-overwrite rule and the arithmetic bound.

### 9.6 Pattern Transfer

Subarray Sums Divisible by K (974) stores frequencies rather than first occurrences to count every qualifying pair.

### 9.7 Memory Hook

Repeat a remainder with a gap of at least two.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) expected.** Scan n values, using expected constant-time map operations and amortized resizing. A conservative bound without hashing assumptions is O(n min(n,k)).

### 10.2 Space Complexity

**O(min(n+1,k)) auxiliary.** Only the first prefix position of each encountered remainder is stored. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) expected | Scan n values, using expected constant-time map operations and amortized resizing. A conservative bound without hashing assumptions is O(n min(n,k)). |
| Auxiliary Space | O(min(n+1,k)) | Only the first prefix position of each encountered remainder is stored. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: modular prefix sum and first-occurrence map.
- Initial map has remainder zero at prefix length zero.
- Earlier positions dominate later ones for length.
- Bounds: expected O(n) time and O(min(n+1,k)) space.
- Hook: equal residues and a gap of two.
- Time O(n) expected. Auxiliary space O(min(n+1,k)).
- Repeat a remainder with a gap of at least two.

## 12. References

- [LeetCode 523 — Continuous Subarray Sum](https://leetcode.com/problems/continuous-subarray-sum/description/)
- [Oracle Java 21 HashMap documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
