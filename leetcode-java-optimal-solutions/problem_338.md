# LeetCode 338 — Counting Bits

## 1. Problem Statement

For each integer from zero through n, calculate how many ones appear in its binary representation. Return the counts at their corresponding indices, without using a built-in population-count routine.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 338 |
| Difficulty | Easy |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Bit Manipulation, binary predecessor reuse |
| Data Structures | Output integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/counting-bits/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n=2 | [0,1,1] | Binary 0 has no ones and 1 and 10 each have one. |
| n=5 | [0,1,1,2,1,2] | The binary values 11 and 101 have two ones each. |

### Constraints

- 0 ≤ n ≤ 100,000.
- The requested follow-up target is one linear pass. The result has n+1 entries.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Removing the lowest bit leaves the binary representation of floor(i/2). Its count is already known in ascending processing order. The removed bit contributes exactly zero or one.

### 2.2 Pattern Recognition

The task asks for counts over a whole consecutive range, not just one integer. Relationships between neighboring binary prefixes allow shared computation.

### 2.3 Optimal Strategy

Seed the result for zero implicitly, then fill answers in ascending order. Use the count at i shifted right once, plus i's least significant bit.

### 2.4 Why This Approach?

Every positive index depends on exactly one earlier entry. The result array doubles as the DP state, which meets the output-size lower bound.

## 3. Interview Explanation

I would reuse counts for smaller numbers instead of counting every bit from scratch. In binary, shifting a positive integer right by one removes its least significant bit and gives the integer divided by two. The remaining bits have the same number of ones as that smaller index, whose answer is already in the output array. The removed bit contributes one if the original value is odd and zero otherwise. So I fill the array from one through n using the count at half the index plus its low bit. The array starts with zero at index zero, which is the base case. This takes one constant amount of work per output entry and no additional table.

## 4. Step-by-Step Algorithm

1. Allocate an integer array of length n+1. Its zero entry is the base case.
2. For i from one through n, read the earlier count at i shifted right by one.
3. Add the least significant bit of i and store the result in entry i.
4. Return the filled array.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] countBits(int n) {
        int[] counts = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            counts[i] = counts[i >>> 1] + (i & 1);
        }
        return counts;
    }
}
```

### Code Explanation

The unsigned right shift computes floor(i/2) for the allowed nonnegative indices. The expression i & 1 isolates the discarded bit.

## 6. Detailed Dry Run

### 6.1 Input

n=7.

### 6.2 Initial State

counts[0]=0, with the remaining positions awaiting calculation.

### 6.3 Execution Trace

| i | Binary | Parent index | Low bit | Count |
| --- | --- | --- | --- | --- |
| 1 | 1 | 0 | 1 | 1 |
| 2 | 10 | 1 | 0 | 1 |
| 3 | 11 | 1 | 1 | 2 |
| 4 | 100 | 2 | 0 | 1 |
| 5 | 101 | 2 | 1 | 2 |
| 6 | 110 | 3 | 0 | 2 |
| 7 | 111 | 3 | 1 | 3 |

### 6.4 Final State and Output

Return [0,1,1,2,1,2,2,3].

## 7. Correctness Reasoning

The base case zero has no one bits. For any positive i the binary digits consist of those of floor(i/2) followed by its low bit. Therefore the recurrence adds precisely the missing bit to the correct earlier count. Since the earlier index is strictly smaller, induction proves every newly written state is correct and the output includes the desired index range.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | n=0 | [0] | Loop is empty. |
| One bit | n=1 | [0,1] | Reuses the base case. |
| Binary boundary | n=8 | [0,1,1,2,1,2,2,3,1] | A power of two has one set bit. |
| Largest n | 100000 | 100001 counts, final entry 6 | Length and index bounds. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for an output for each consecutive integer and a binary operation that links it to a smaller value.

### 9.2 Problem-Solving Mental Model

Remove the easiest digit to count and reuse the state for the remaining prefix.

### 9.3 Key Insight to Remember

Right shift drops exactly one bit, whose value is the only difference in population count.

### 9.4 Common Mistakes and Pitfalls

Include index n, seed index zero, and do not call Integer.bitCount in the submission.

### 9.5 Interviewer Expectations

Derive the recurrence and distinguish output space from workspace.

### 9.6 Pattern Transfer

The same binary-prefix recurrence can aggregate other bit properties whose update depends on the appended low bit.

### 9.7 Memory Hook

Count half the number and add its last bit.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+1).** Write one constant-time recurrence for each positive index after initializing the result array.

### 10.2 Space Complexity

**O(1) auxiliary.** Store no separate state table beyond the required result. **Θ(n+1) output.** Return one count for each integer from zero through n.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+1) | Write one constant-time recurrence for each positive index after initializing the result array. |
| Auxiliary Space | O(1) | Store no separate state table beyond the required result. |
| Output Space | Θ(n+1) | Return one count for each integer from zero through n. |

## 11. Quick Revision Notes

- Pattern: bitwise DP in the result array.
- Parent is i shifted right once.
- Contribution is i & 1.
- Θ(n+1) time, O(1) auxiliary space.
- Count half the number and add its last bit.

## 12. References

- [LeetCode 338 — Counting Bits](https://leetcode.com/problems/counting-bits/description/)
