# LeetCode 1304 — Find N Unique Integers Sum up to Zero

## 1. Problem Statement

Return any array of n pairwise distinct integers whose sum is zero. The order and the choice of valid integers are unrestricted.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1304 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Constructive pairing |
| Data Structures | Output integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-n-unique-integers-sum-up-to-zero/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 5 | [-1,1,-2,2,0] | The two pairs cancel and zero supplies the fifth value. |
| n = 2 | [-1,1] | The entries are different and their sum is zero. |

### Constraints

- 1 ≤ n ≤ 1000.
- The implemented construction uses magnitudes at most 500 and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For a positive integer k, the pair −k,k contributes two distinct entries and has total zero. When n is odd, use zero as the one unpaired entry.

### 2.2 Pattern Recognition

The prompt allows any valid output and asks only for uniqueness and a sum. Look for small independent pieces satisfying the target sum by construction.

### 2.3 Optimal Strategy

Allocate an array of length n. For each magnitude from 1 through floor(n/2), fill two consecutive slots with its negative and positive values. In the odd case the last slot stays at Java's default value zero.

### 2.4 Why This Approach?

The construction makes no trial choices and requires no set or sum calculation. It performs exactly the output-size work needed to return n values.

## 3. Interview Explanation

I would construct the numbers instead of searching for them. For each positive magnitude I can produce its negative and positive values, which are distinct and sum to zero. I use magnitudes from one through half of n rounded down, so every magnitude contributes one pair and no two pairs share an entry. If n is even, those pairs fill the array. If n is odd, exactly one slot remains and I leave it at zero, which is distinct from all of the paired values. That also handles n equal to one. The algorithm writes the required number of entries in linear time, and apart from the output array it uses only a loop counter.

## 4. Step-by-Step Algorithm

1. Allocate an int array of length n, initialized to zeros.
2. For magnitudes 1 through n/2, compute the next pair's starting index.
3. Write the negative magnitude at that index and the positive magnitude at the next index.
4. Return the array, retaining the unmodified zero slot only when n is odd.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] sumZero(int n) {
        int[] result = new int[n];
        for (int magnitude = 1; magnitude <= n / 2; magnitude++) {
            int index = 2 * (magnitude - 1);
            result[index] = -magnitude;
            result[index + 1] = magnitude;
        }
        return result;
    }
}
```

### Code Explanation

Positive magnitudes start at one to avoid generating duplicate zeros. The pair starting index is twice the zero-based pair number.

## 6. Detailed Dry Run

### 6.1 Input

n = 5.

### 6.2 Initial State

The output is [0,0,0,0,0], and two magnitudes will be processed.

### 6.3 Execution Trace

| Magnitude | Indices assigned | Values | Array |
| --- | --- | --- | --- |
| 1 | 0,1 | −1,1 | [-1,1,0,0,0] |
| 2 | 2,3 | −2,2 | [-1,1,-2,2,0] |

### 6.4 Final State and Output

Return [-1,1,-2,2,0]. It has five pairwise distinct values with sum zero.

## 7. Correctness Reasoning

Every emitted pair sums to zero. Distinct positive magnitudes make all positive values distinct, all negative values distinct, and a positive cannot equal a negative. The loop fills 2·floor(n/2) slots. When n is odd, the one remaining zero is distinct from every written entry and preserves the total. This proves length, uniqueness, and sum together.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | n = 1 | [0] | The loop is empty. |
| Even | n = 2 | [-1,1] | Every slot is paired. |
| Odd | n = 5 | [-1,1,-2,2,0] | A single zero fills the final slot. |
| Maximum | n = 1000 | 1000 distinct entries ±1 through ±500 | The length and magnitudes stay in range. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for "any" output and a balance equation that pairs of opposite values satisfy.

### 9.2 Problem-Solving Mental Model

Make local contributions cancel and handle parity separately.

### 9.3 Key Insight to Remember

Every distinct positive magnitude gives a zero-sum pair, and zero handles odd cardinality.

### 9.4 Common Mistakes and Pitfalls

Start magnitudes at one and leave only one zero in the odd case.

### 9.5 Interviewer Expectations

Show that the same construction proves the sum and uniqueness properties.

### 9.6 Pattern Transfer

Opposite-pair constructions are useful for symmetric zero-sum sets and other tasks requiring a neutral total.

### 9.7 Memory Hook

Pair each magnitude with its negative.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Allocate n output slots and write a pair per magnitude, with one default zero slot when n is odd.

### 10.2 Space Complexity

**O(1) auxiliary.** The loop needs only its magnitude and the array index arithmetic. **Θ(n) output.** The contract requires n returned integers.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Allocate n output slots and write a pair per magnitude, with one default zero slot when n is odd. |
| Auxiliary Space | O(1) | The loop needs only its magnitude and the array index arithmetic. |
| Output Space | Θ(n) | The contract requires n returned integers. |

## 11. Quick Revision Notes

- Pattern: constructive cancellation.
- Even n needs pairs only, and odd n adds one zero.
- Output construction is linear and optimal in size.
- Θ(n) time, O(1) auxiliary space.
- Pair each magnitude with its negative.

## 12. References

- [LeetCode 1304 — Find N Unique Integers Sum up to Zero](https://leetcode.com/problems/find-n-unique-integers-sum-up-to-zero/description/)
