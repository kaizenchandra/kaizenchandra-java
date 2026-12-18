# LeetCode 974 — Subarray Sums Divisible by K

## 1. Problem Statement

Count all nonempty contiguous subarrays of nums whose sum is an integer multiple of k. Zero and negative multiples qualify. The input array remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 974 |
| Difficulty | Medium |
| Primary Pattern | Prefix Sum |
| Supporting Patterns | Modular arithmetic, frequency counting |
| Data Structures | Primitive remainder counts |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/subarray-sums-divisible-by-k/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| nums = [4,5,0,-2,-3,1], k = 5 | 7 | Examples include [5], [0], and [-2,-3]. |
| nums = [5], k = 9 | 0 | The only subarray sum is not a multiple of 9. |

### Constraints

- 1 ≤ nums.length ≤ 30,000, −10,000 ≤ nums[i] ≤ 10,000, and 2 ≤ k ≤ 10,000.
- The maximum number of subarrays is 450,015,000, which fits int. Negative remainders require normalization before indexing.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A subarray sum is the difference between two prefix sums. That difference is divisible by k if and only if both prefix sums lie in the same remainder class.

### 2.2 Pattern Recognition

Contiguity suggests prefix differences, and divisibility reduces the numeric prefix sums to a small set of equivalence classes.

### 2.3 Optimal Strategy

Record one occurrence of remainder zero for the empty prefix. Add each next value to the current remainder, normalize to [0,k−1], and add the number of earlier prefixes with that remainder. Then increment its frequency.

### 2.4 Why This Approach?

A single lookup counts all valid subarrays ending at the current index, eliminating repeated examination of earlier starts.

## 3. Interview Explanation

I would use prefix sums because subtracting two prefixes gives the sum between them. That sum is divisible by k exactly when the prefixes have equal remainders modulo k. I keep how often each remainder has occurred, starting with the empty prefix in remainder zero. When I read the next value, I update the running remainder and normalize it into a nonnegative index, since the array can contain negative numbers. Every earlier prefix with that remainder creates one valid subarray ending here. I add that count before recording the current prefix so I do not count a zero-length interval. This scans the array once and uses k counters. Under the stated bounds, both the arithmetic and total count fit in int.

## 4. Step-by-Step Algorithm

1. Allocate k zero counters and set the zero-remainder count to one.
2. For each value, update the remainder using % k and add k if it is negative.
3. Add the counter at the current remainder to the answer.
4. Increment that counter and continue. Return the answer.

## 5. Optimal Java Solution

```java
class Solution {
    public int subarraysDivByK(int[] nums, int k) {
        int[] counts = new int[k];
        counts[0] = 1;
        int remainder = 0;
        int answer = 0;
        for (int value : nums) {
            remainder = (remainder + value) % k;
            if (remainder < 0) {
                remainder += k;
            }
            answer += counts[remainder];
            counts[remainder]++;
        }
        return answer;
    }
}
```

### Code Explanation

The running remainder is enough because adding a value preserves congruence with the full prefix sum. The single correction after % puts every negative residue in the array domain.

## 6. Detailed Dry Run

### 6.1 Input

nums = [4,5,0,-2,-3,1], k = 5.

### 6.2 Initial State

The current remainder and result are zero. counts[0] = 1 for the empty prefix.

### 6.3 Execution Trace

| Value | New remainder | Earlier frequency | Answer after update |
| --- | --- | --- | --- |
| 4 | 4 | 0 | 0 |
| 5 | 4 | 1 | 1 |
| 0 | 4 | 2 | 3 |
| −2 | 2 | 0 | 3 |
| −3 | 4 | 3 | 6 |
| 1 | 0 | 1 | 7 |

### 6.4 Final State and Output

Return 7. The final zero remainder adds the whole array using its empty starting prefix.

## 7. Correctness Reasoning

For prefixes at positions l and r with l<r, their difference P[r]−P[l] is the corresponding nonempty subarray sum. Divisibility holds precisely when the normalized remainders are equal. The counted frequencies contain exactly earlier prefixes before each update, so adding the current bucket counts all valid intervals ending at r and none ending elsewhere. After incrementing the bucket, the invariant holds for the following step. The sum of these counts is the desired total.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No match | [5], k = 9 | 0 | Empty starting prefix has a different remainder. |
| Zero | [0], k = 2 | 1 | Zero is divisible. |
| Negative residue | [−1,2,9], k = 2 | 2 | Counts [2] and the full array. |
| Maximum count | 30,000 zeros, k = 2 | 450015000 | All intervals qualify and fit int. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for contiguous ranges, divisibility, and repeated congruence among prefix sums.

### 9.2 Problem-Solving Mental Model

Convert a divisibility test on a difference into equality of canonical remainder classes.

### 9.3 Key Insight to Remember

Equal normalized prefix remainders identify exactly the divisible subarrays.

### 9.4 Common Mistakes and Pitfalls

Seed the empty prefix, normalize Java's negative remainder, and count prior prefixes before incrementing.

### 9.5 Interviewer Expectations

Explain why the subarray is nonempty and why repeated remainders represent multiple starting positions.

### 9.6 Pattern Transfer

Remainder bucketing can also count other prefix-difference properties determined by modular classes.

### 9.7 Memory Hook

Same remainder means divisible difference.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+k).** Process n elements with constant modular and counting work, and initialize k count slots.

### 10.2 Space Complexity

**O(k) auxiliary.** Store a frequency for each remainder in [0,k−1]. **O(1) output.** Return the number of divisible subarrays.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+k) | Process n elements with constant modular and counting work, and initialize k count slots. |
| Auxiliary Space | O(k) | Store a frequency for each remainder in [0,k−1]. |
| Output Space | O(1) | Return the number of divisible subarrays. |

## 11. Quick Revision Notes

- Pattern: prefix congruence frequencies.
- A zero bucket starts with the empty prefix.
- Look up the old count before recording the new prefix.
- Θ(n+k) time, O(k) auxiliary space.
- Same remainder means divisible difference.

## 12. References

- [LeetCode 974 — Subarray Sums Divisible by K](https://leetcode.com/problems/subarray-sums-divisible-by-k/description/)
