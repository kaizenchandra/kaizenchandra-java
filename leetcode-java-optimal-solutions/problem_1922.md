# LeetCode 1922 — Count Good Numbers

## 1. Problem Statement

Count length-n decimal digit strings whose even zero-based positions contain an even digit and whose odd positions contain a prime digit. Leading zeros are allowed. Return the count modulo 1,000,000,007.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1922 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Combinatorics, modular binary exponentiation |
| Data Structures | Scalar long state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-good-numbers/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=1` | `5` | The position can hold 0,2,4,6,8. |
| `n=4` | `400` | Two even positions have five choices each and two odd positions have four. |

### Constraints

- `1 ≤ n ≤ 10¹⁵`. The method receives n as a long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Even positions have five independent choices and odd positions have four. Pair consecutive even and odd positions to get twenty choices per pair.

### 2.2 Pattern Recognition

A large count of repeated independent choices under a modulus calls for exponentiation by squaring.

### 2.3 Optimal Strategy

Compute `20^(n/2)` modulo the given prime. Initialize the accumulator with 5 for a remaining unpaired even position when n is odd, otherwise 1.

### 2.4 Why This Approach?

Grouping positions gives one exponent instead of two, and modular reduction after each multiplication prevents overflow of the mathematical product.

## 3. Interview Explanation

I would first count choices per position. At an even index the digit can be zero, two, four, six, or eight, giving five choices. At an odd index the prime digits are two, three, five, and seven, giving four choices. The choices are independent, so each adjacent even-odd pair contributes twenty possibilities. If the length is odd, there is one more even position, which contributes a factor of five. Then I compute the power of twenty by binary exponentiation. For each set bit of the pair count I multiply the accumulator by the current power, square that power, and move to the next bit. Taking the modulus at each step keeps products within long. Time is logarithmic and space is constant.

## 4. Step-by-Step Algorithm

1. Compute the pair exponent n/2 and set the initial result to one or five depending on parity.
2. Initialize the current power to twenty.
3. While the exponent remains positive, multiply the result by the power modulo M when the low bit is set.
4. Square the power modulo M and advance the exponent by a right shift.
5. Return the result as int.

## 5. Optimal Java Solution

```java
class Solution {
    public int countGoodNumbers(long n) {
        long modulus = 1_000_000_007L;
        long result = (n & 1) == 0 ? 1 : 5;
        long power = 20;
        for (long exponent = n / 2; exponent != 0; exponent >>>= 1) {
            if ((exponent & 1) != 0) {
                result = result * power % modulus;
            }
            power = power * power % modulus;
        }
        return (int) result;
    }
}
```

### Code Explanation

Both multiplicands stay smaller than the modulus. Their product is below `(10⁹+7)²`, safely under Long.MAX_VALUE.

## 6. Detailed Dry Run

### 6.1 Input

`n=5`.

### 6.2 Initial State

Two pairs, one extra even position. Result 5, power 20, exponent 2.

### 6.3 Execution Trace

| Exponent before | Low bit | Result after multiplication | Power squared |
| --- | --- | --- | --- |
| 2 | 0 | 5 | 400 |
| 1 | 1 | 2000 | 160000 |

### 6.4 Final State and Output

Return 2000.

## 7. Correctness Reasoning

The product rule gives twenty independent choices for each even-odd pair and five for an unmatched even position. Binary exponentiation maintains result times power raised to the remaining exponent equal to the desired total modulo M. A set bit moves one factor into result, and squaring power while halving the remaining exponent preserves the product. At exponent zero only result remains.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One position | `1` | `5` | No pairs. |
| One pair | `2` | `20` | No extra factor. |
| Two pairs and one extra | `5` | `2000` | Combines odd length with exponent bits. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Independent recurring choices form a power with a very large exponent.

### 9.2 Problem-Solving Mental Model

Group equal-position patterns before converting their count to a modular power.

### 9.3 Key Insight to Remember

One even-odd pair contributes exactly 20 choices, and any leftover position is even.

### 9.4 Common Mistakes and Pitfalls

Prime digits do not include 1. Leading zero is legal and multiplication must use long.

### 9.5 Interviewer Expectations

Derive the pair product and prove modular exponentiation correctness.

### 9.6 Pattern Transfer

Pow(x, n) (50) uses the same binary exponent traversal for ordinary powers.

### 9.7 Memory Hook

One pair gives twenty; an extra even digit gives five.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n+1)).** Binary exponentiation processes one bit of the pair count per iteration.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep the modular product, power, and remaining exponent. **O(1) output.** Return one residue.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(n+1)) | Binary exponentiation processes one bit of the pair count per iteration. |
| Auxiliary Space | O(1) | Keep the modular product, power, and remaining exponent. |
| Output Space | O(1) | Return one residue. |

## 11. Quick Revision Notes

- Pattern is modular binary exponentiation.
- Use 20 to the pair count with factor five only for odd length.
- Time O(log(n+1)). Auxiliary space O(1).
- One pair gives twenty; an extra even digit gives five.

## 12. References

- [LeetCode 1922 — Count Good Numbers](https://leetcode.com/problems/count-good-numbers/description/)
