# LeetCode 560 — Subarray Sum Equals K

## 1. Problem Statement

Return how many nonempty contiguous subarrays of `nums` sum to `k`. Count different index ranges separately even if their values are identical. Negative integers and zeros may appear. The solution leaves `nums` unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 560 |
| Difficulty | Medium |
| Primary Pattern | Prefix Sum |
| Supporting Patterns | Hashing; frequency counting |
| Data Structures | HashMap and scalar prefix sums |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/subarray-sum-equals-k/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,1,1], k = 2` | `2` | Either pair of adjacent ones qualifies. |
| `[0,0], k = 0` | `3` | Both singletons and the length-two range qualify. |

### Constraints

- `1 <= nums.length <= 20,000`, `-1000 <= nums[i] <= 1000`.
- `-10,000,000 <= k <= 10,000,000` and prefix sums lie in `[-20,000,000,20,000,000]`.
- The maximum count is `20,000 * 20,001 / 2 = 200,010,000`, which fits in int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The sum between two boundaries is the difference of their prefix sums. For a current prefix sum `p`, every earlier boundary at sum `p - k` contributes one valid interval ending here.

### 2.2 Pattern Recognition

The problem asks for an exact sum and counts all ranges. Negative values prevent the monotonic behavior needed for classic sum windows. Prefix differences preserve the necessary boundary relationships even when sums fluctuate.

### 2.3 Optimal Strategy

Seed a frequency map with the empty prefix. Scan elements, add to the running sum, and count matching earlier prefixes before adding the current prefix to the table.

### 2.4 Why This Approach?

A frequency lookup counts all compatible starts at once. It avoids revisiting every potential start while keeping separate occurrences of the same prefix.

## 3. Interview Explanation

I'll define a prefix sum at each boundary between elements. A range ending at the current boundary has sum k exactly when the earlier prefix is the current prefix minus k. So I can count all valid starts with a frequency map of the boundaries I've already passed. I'll seed the map with sum zero to handle ranges starting at index zero. On each element I update the running sum, read the frequency of the required complement, and then record the new boundary. Querying before insertion prevents counting an empty interval when k is zero. This takes expected linear time with hashing, and the map can contain a linear number of distinct prefix sums.

## 4. Step-by-Step Algorithm

1. Set the running prefix and answer to zero, and initialize the map with one occurrence of prefix zero.
2. For each element, add it to the running prefix.
3. Add the current frequency of `prefix - k` to the answer.
4. Record one more occurrence of the current prefix, then continue.
5. Return the total count.

## 5. Optimal Java Solution

```java
import java.util.HashMap;
import java.util.Map;

class Solution {
    public int subarraySum(int[] nums, int k) {
        Map<Integer, Integer> counts = new HashMap<>();
        counts.put(0, 1);
        int prefix = 0;
        int answer = 0;

        for (int value : nums) {
            prefix += value;
            answer += counts.getOrDefault(prefix - k, 0);
            counts.merge(prefix, 1, Integer::sum);
        }
        return answer;
    }
}
```

### Code Explanation

`getOrDefault` handles a missing complement as zero valid starts. Using `merge` after counting increments the table for future endpoints only.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [1,-1,0,1]`, `k = 0`.

### 6.2 Initial State

Prefix 0, answer 0, frequencies `{0:1}`.

### 6.3 Execution Trace

| Index | Value | Prefix | Matching earlier boundaries | Total | Frequencies after |
| --- | --- | --- | --- | --- | --- |
| 0 | 1 | 1 | 0 | 0 | `{0:1,1:1}` |
| 1 | -1 | 0 | 1 | 1 | `{0:2,1:1}` |
| 2 | 0 | 0 | 2 | 3 | `{0:3,1:1}` |
| 3 | 1 | 1 | 1 | 4 | `{0:3,1:2}` |

### 6.4 Final State and Output

The four zero-sum intervals are `[0,1]`, `[0,2]`, `[2,2]`, and `[1,3]`, expressed as inclusive index ranges.

## 7. Correctness Reasoning

Before each lookup the map contains all strictly earlier prefix boundaries, including the empty prefix. The initial map establishes this at the first element. For each ending boundary, subtracting an earlier prefix gives the corresponding nonempty contiguous sum, so the retrieved frequency counts exactly the correct starts. Recording the current boundary preserves the invariant. Every qualifying range has a unique ending boundary, so summing contributions counts every range once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single zero | `[0], 0` | `1` | The initial prefix counts the singleton. |
| Negative target | `[-1,-1,1], -2` | `1` | Works when running sums decrease. |
| Repeated prefix | `[0,0,0], 0` | `6` | Multiplicity matters. |
| No match | `[1], 2` | `0` | Missing map entries contribute zero. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

You need a count of exact-sum contiguous ranges whose values may have both signs.

### 9.2 Problem-Solving Mental Model

Fix the ending boundary and turn unknown start positions into a lookup by their prefix value.

### 9.3 Key Insight to Remember

A valid start is a previous prefix exactly k below the current prefix.

### 9.4 Common Mistakes and Pitfalls

Using a set counts each prefix value only once. Omitting the empty prefix misses ranges starting at the first element, and inserting before querying can count an empty range.

### 9.5 Interviewer Expectations

Derive the difference identity, explain the required insertion order, and check sum and answer bounds.

### 9.6 Pattern Transfer

LeetCode 1 — Two Sum finds a complementary prior value. Here the values are boundary sums, and frequency rather than a single index is required.

### 9.7 Memory Hook

Count the previous complement, then record this boundary.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Expected O(n).** Each of the n elements triggers a constant number of hash operations. Lookup is average constant time under good dispersion, and table growth is amortized.

### 10.2 Space Complexity

**O(n) auxiliary.** There can be n + 1 distinct prefixes including the empty prefix. **O(1) output.** The output is one count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Expected O(n) | Each of the n elements triggers a constant number of hash operations. Lookup is average constant time under good dispersion, and table growth is amortized. |
| Auxiliary Space | O(n) | There can be n + 1 distinct prefixes including the empty prefix. |
| Output Space | O(1) | The output is one count. |

## 11. Quick Revision Notes

- Pattern and state — prefix differences with a frequency map.
- Invariant — lookup frequencies refer only to earlier boundaries.
- Boundary — seed one zero for the empty prefix.
- Pitfall — query before increment when k can be zero.
- Time Expected O(n). Auxiliary space O(n).
- Count the previous complement, then record this boundary.

## 12. References

- [LeetCode 560 — Subarray Sum Equals K](https://leetcode.com/problems/subarray-sum-equals-k/description/)
- [Oracle Java 21 HashMap documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
