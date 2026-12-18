# LeetCode 829 — Consecutive Numbers Sum

## 1. Problem Statement

Return the number of ways a positive integer n can be written as the sum of one or more consecutive positive integers in increasing order. A singleton [n] is included.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 829 |
| Difficulty | Hard |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Odd divisor counting, prime factorization |
| Data Structures | Integer counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/consecutive-numbers-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 9 | 3 | The sequences are [9], [4,5], and [2,3,4]. |
| n = 8 | 1 | Only the singleton [8] works. |

### Constraints

- 1 ≤ n ≤ 1,000,000,000.
- Trial division up to the square root of the odd part is feasible. A long product in the loop condition avoids overflow assumptions for factor squaring.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A representation of length k starting at a satisfies 2n=k(2a+k−1). The two factors have opposite parity. Each odd divisor d of n gives the factor pair d and 2(n/d), and exactly one choice of these factors as the length gives a positive start.

### 2.2 Pattern Recognition

Consecutive numbers give an arithmetic-series equation and the problem asks for a count. Factoring the equation, with its parity and positivity constraints, transforms the possible lengths into odd divisors.

### 2.3 Optimal Strategy

Strip every factor of two. Factor the remaining odd number through odd trial divisors. For each prime present with exponent e, multiply the divisor count by e+1. A leftover greater than one is prime and doubles the count.

### 2.4 Why This Approach?

Counting prime exponents counts every odd divisor directly instead of iterating through possible lengths. Removing powers of two can sharply reduce the trial division range.

## 3. Interview Explanation

I would write the sum of k consecutive integers starting at a as k times two a plus k minus one, divided by two. The two factors of twice n have opposite parity. If d is the odd factor, the even one is twice n divided by d. Each odd divisor of n gives exactly one positive-start representation: using the odd factor as the length and using the even factor as the length give starting values that add to one, so exactly one is positive. This reduces the problem to counting odd divisors. I strip the factors of two, then prime-factor the odd part. A prime that occurs e times contributes e plus one choices to a divisor. Trial division takes at most square-root time in the odd part.

## 4. Step-by-Step Algorithm

1. Remove powers of two from n by shifting away all trailing zero bits.
2. Initialize the divisor count to one.
3. Try odd divisors beginning at three while their square does not exceed the remaining odd factor.
4. For each candidate divide it out fully and multiply the answer by the exponent plus one.
5. If a prime factor remains, multiply by two, then return the count.

## 5. Optimal Java Solution

```java
class Solution {
    public int consecutiveNumbersSum(int n) {
        int remaining = n >>> Integer.numberOfTrailingZeros(n);
        int ways = 1;
        for (int factor = 3; (long) factor * factor <= remaining; factor += 2) {
            int choices = 1;
            while (remaining % factor == 0) {
                remaining /= factor;
                choices++;
            }
            ways *= choices;
        }
        return remaining > 1 ? ways * 2 : ways;
    }
}
```

### Code Explanation

The loop bound uses the shrinking remaining factor, so if it ends with a remainder greater than one that remainder is prime. Integer.numberOfTrailingZeros supports removing all twos at once for positive n.

## 6. Detailed Dry Run

### 6.1 Input

n = 90.

### 6.2 Initial State

The odd part of 90 is 45 and the divisor count begins at one.

### 6.3 Execution Trace

| Stage | Remaining before | Divisions | Remaining after | Divisor count |
| --- | --- | --- | --- | --- |
| Strip twos | 90 | One factor 2 | 45 | 1 |
| Trial factor 3 | 45 | Two factors 3 | 5 | 3 |
| Square bound reached | 5 | Next candidate 5 has square 25 | 5 | 3 |
| Final prime | 5 | One remaining factor | 1 conceptually | 6 |

### 6.4 Final State and Output

Return 6, the count of odd divisors {1,3,5,9,15,45}.

## 7. Correctness Reasoning

For any valid representation, 2n=k(2a+k−1), where one factor is odd and one even. Let d be the odd factor and let q=n/d, so the even factor is 2q. These yield starts q−(d−1)/2 for length d and (d+1)/2−q for length 2q. The starts are integers adding to one, so exactly one is at least one. Hence every odd divisor gives exactly one allowed representation and every representation recovers that odd divisor. Prime factorization enumerates every exponent choice for each odd divisor independently, giving the product of (e+1). The algorithm computes this product exactly.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | 1 | 1 | Singleton only. |
| Power of two | 8 | 1 | Odd part is one. |
| Odd prime | 13 | 2 | One prime gives two divisors. |
| Several odd factors | 90 | 6 | Exponents 2 and 1. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for sums of consecutive integers with a positivity restriction and a target that can be factored.

### 9.2 Problem-Solving Mental Model

Write the series equation and analyze factor parity. Check which factor orientation keeps the first term positive.

### 9.3 Key Insight to Remember

Every odd divisor yields exactly one sequence of consecutive positive terms.

### 9.4 Common Mistakes and Pitfalls

Count the singleton, omit powers of two in the divisor count, and account for a remaining prime after the trial loop.

### 9.5 Interviewer Expectations

Prove the odd-divisor bijection rather than citing it without deriving the starting values.

### 9.6 Pattern Transfer

Arithmetic-series factor equations can also recover valid starting values and lengths for variants that ask to enumerate representations.

### 9.7 Memory Hook

Remove twos and count the divisors that remain.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(√m) worst case.** Strip powers of two with a trailing-zero count and trial-divide the remaining odd part m by odd candidates up to its shrinking square root.

### 10.2 Space Complexity

**O(1) auxiliary.** Store only the remaining factor, current exponent contribution, and count. **O(1) output.** Return the number of representations.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(√m) worst case | Strip powers of two with a trailing-zero count and trial-divide the remaining odd part m by odd candidates up to its shrinking square root. |
| Auxiliary Space | O(1) | Store only the remaining factor, current exponent contribution, and count. |
| Output Space | O(1) | Return the number of representations. |

## 11. Quick Revision Notes

- Pattern: count odd divisors by prime exponents.
- Length factors of twice n have opposite parity.
- Exactly one factor orientation yields a positive start.
- O(√m) worst case time, O(1) auxiliary space.
- Remove twos and count the divisors that remain.

## 12. References

- [LeetCode 829 — Consecutive Numbers Sum](https://leetcode.com/problems/consecutive-numbers-sum/description/)
