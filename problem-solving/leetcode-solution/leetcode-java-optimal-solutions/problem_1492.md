# LeetCode 1492 — The kth Factor of n

## 1. Problem Statement

Given n and k, list the positive divisors of n in increasing order conceptually and return the kth, with rank starting at one. Return −1 if n has fewer than k divisors.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1492 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Factor pairs, ordered enumeration |
| Data Structures | Scalar divisor cursor |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/the-kth-factor-of-n/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=12, k=3` | `3` | The factors are 1,2,3,4,6,12. |
| `n=4, k=4` | `-1` | Only 1,2,4 exist. |

### Constraints

- `1 ≤ k ≤ n ≤ 1000`. The follow-up asks for an approach faster than scanning all n candidates.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every divisor above √n pairs with one below √n. Visiting small divisors in decreasing order produces their partners in increasing order.

### 2.2 Pattern Recognition

Divisor queries suggest factor pairs, and ordered output can be obtained by scanning those pairs in two complementary directions.

### 2.3 Optimal Strategy

Scan candidates up to √n, decrementing k for each small factor. If unresolved, scan the same candidates backward and count their larger partners, skipping an equal square-root partner.

### 2.4 Why This Approach?

The algorithm enumerates factors in exact rank order without collecting or sorting them and with only O(√n) candidate checks.

## 3. Interview Explanation

I would use factor pairs. If d divides n, n divided by d also divides it, and at least one of the pair is at most the square root. I first walk the small candidates in ascending order, decrementing the remaining rank each time I find a divisor. If the answer is not among those, I walk the small candidates backward. Their complementary factors then appear in increasing order because n divided by d grows as d gets smaller. For a perfect square I skip the repeated partner at the square root. If I run out of candidates, the requested rank does not exist. This just uses a divisor cursor and rank counter, with square-root time and constant space.

## 4. Step-by-Step Algorithm

1. Enumerate divisors from 1 through the largest integer d with d² ≤ n, returning when rank reaches zero.
2. Start from that largest candidate and scan downward.
3. When it divides n and d² differs from n, count partner n/d and return if it reaches the requested rank.
4. Return −1 if both scans finish.

## 5. Optimal Java Solution

```java
class Solution {
    public int kthFactor(int n, int k) {
        int divisor = 1;
        for (; divisor * divisor <= n; divisor++) {
            if (n % divisor == 0 && --k == 0) {
                return divisor;
            }
        }
        for (divisor--; divisor >= 1; divisor--) {
            if (divisor * divisor != n && n % divisor == 0 && --k == 0) {
                return n / divisor;
            }
        }
        return -1;
    }
}
```

### Code Explanation

Use the integer square test to avoid rounding. The maximum product used by the condition is safely below the int limit for n≤1000.

## 6. Detailed Dry Run

### 6.1 Input

`n=36, k=7`.

### 6.2 Initial State

The rank counter starts at 7. The largest small candidate is 6.

### 6.3 Execution Trace

| Phase | Divisor candidates relevant to rank | Factor emitted | Remaining rank |
| --- | --- | --- | --- |
| Forward | 1,2,3,4,6 divide; 5 does not | 1,2,3,4,6 | 2 |
| Backward | 6 is self-paired, 5 does not divide | None | 2 |
| Backward | 4 | 9 | 1 |
| Backward | 3 | 12 | 0 |

### 6.4 Final State and Output

Return 12, the seventh positive divisor of 36.

## 7. Correctness Reasoning

Each factor occurs in one pair `d,n/d` where d≤√n. The forward scan lists all smaller factors in order. After omitting the square root if duplicated, every backward partner is greater than √n and appears in increasing order. The rank counter therefore reaches zero exactly at the kth factor or stays positive if it does not exist.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Identity | `1,1` | `1` | Self-paired smallest value. |
| Prime second factor | `13,2` | `13` | Only pair is 1 and n. |
| Square beyond count | `4,4` | `-1` | Root counted once. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

To enumerate factors, one partner of each pair is at most √n.

### 9.2 Problem-Solving Mental Model

Recover the required ordering by reversing the order of the small divisor candidates before mapping to partners.

### 9.3 Key Insight to Remember

The square root is the only factor that can equal its own partner.

### 9.4 Common Mistakes and Pitfalls

Include the boundary square in the first loop and skip it in the second.

### 9.5 Interviewer Expectations

Prove enumeration order and explain why only square-root candidates are needed.

### 9.6 Pattern Transfer

Perfect Squares (279) also bounds a numerical candidate loop by the integer square root.

### 9.7 Memory Hook

Small factors forward, large partners backward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(√n).** Visit small divisor candidates once ascending and at most once descending.

### 10.2 Space Complexity

**O(1) auxiliary.** Store only n, the remaining rank, and the divisor. **O(1) output.** Return one factor or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(√n) | Visit small divisor candidates once ascending and at most once descending. |
| Auxiliary Space | O(1) | Store only n, the remaining rank, and the divisor. |
| Output Space | O(1) | Return one factor or −1. |

## 11. Quick Revision Notes

- Pattern is two ordered factor-pair scans.
- A perfect-square root contributes exactly once.
- Time O(√n). Auxiliary space O(1).
- Small factors forward, large partners backward.

## 12. References

- [LeetCode 1492 — The kth Factor of n](https://leetcode.com/problems/the-kth-factor-of-n/description/)
