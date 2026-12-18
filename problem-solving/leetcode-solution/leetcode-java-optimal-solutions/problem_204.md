# LeetCode 204 — Count Primes

## 1. Problem Statement

Return how many prime integers are strictly less than n. A prime is greater than one and divisible by only one and itself.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 204 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Sieve of Eratosthenes |
| Data Structures | Odd-only boolean array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-primes/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=10` | `4` | The primes are 2, 3, 5, and 7. |
| `n=2` | `0` | The bound itself is excluded. |

### Constraints

- `0 ≤ n ≤ 5,000,000`. Candidate storage and batched composite marking are feasible.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A prime factor eliminates all of its multiples in one pass. Even candidates can be skipped after counting 2, and marking for each odd prime can begin at its square.

### 2.2 Pattern Recognition

The task asks for all primes below one moderate bound. Reusing composite markings across candidates gives a sieve.

### 2.3 Optimal Strategy

Use an odd-indexed boolean array with index x/2 for odd x. For each unmarked odd p with p² below n, mark p², p²+2p, and later odd multiples. Then count unmarked odd values from 3 and add one for 2.

### 2.4 Why This Approach?

Smaller multiples of p are already marked by smaller factors. The odd-only representation halves the needed candidate storage and marking passes.

## 3. Interview Explanation

I would use a sieve because we need to count all primes below a fixed bound. I handle 2 directly and store flags only for odd numbers. For each odd candidate p up to the square root of the bound, I skip it if a smaller factor already marked it. Otherwise p is prime, so I mark its odd multiples. I start at p squared, because a lower multiple has a smaller prime factor and was already handled. I step by twice p to stay on odd values. At the end I count unmarked odd candidates starting at three and add the prime two. The marking cost is O(n log log n), from the sum over prime reciprocals, and the boolean storage is O(n) with roughly half of the input bound in flags.

## 4. Step-by-Step Algorithm

1. Return zero for n at most two. Allocate the odd-candidate flags.
2. Visit odd p from 3 while p squared is less than n.
3. For each unmarked p, mark its odd multiples starting at p squared and increasing by 2p.
4. Count unmarked odd values from 3 below n, including 2 separately.

## 5. Optimal Java Solution

```java
class Solution {
    public int countPrimes(int n) {
        if (n <= 2) {
            return 0;
        }
        boolean[] composite = new boolean[n / 2];
        for (int p = 3; p * p < n; p += 2) {
            if (!composite[p / 2]) {
                for (int value = p * p; value < n; value += 2 * p) {
                    composite[value / 2] = true;
                }
            }
        }
        int count = 1;
        for (int value = 3; value < n; value += 2) {
            if (!composite[value / 2]) {
                count++;
            }
        }
        return count;
    }
}
```

### Code Explanation

`value / 2` maps odd values to unique slots. The bound excludes n from both marking and final counting. At the maximum n the terminating square check and last increment both fit int.

## 6. Detailed Dry Run

### 6.1 Input

`n=20`.

### 6.2 Initial State

All odd composite flags are false; 2 is counted separately.

### 6.3 Execution Trace

| Phase | Candidate | Action | New odd composites |
| --- | --- | --- | --- |
| Sieve | p=3 | Mark with stride 6 below 20 | 9,15 |
| Stop sieve | p=5 | Square is 25 | None |
| Count | Odd 3 through 19 | Skip 9 and 15 | 3,5,7,11,13,17,19 remain |

### 6.4 Final State and Output

Return 8, the seven surviving odds plus 2.

## 7. Correctness Reasoning

Only products of integers greater than one are marked. Every odd composite x below n has a smallest prime factor p ≤ √x, and x/p is odd and at least p. Thus x appears in p's odd-multiple sequence starting at p². The p loop reaches that divisor, which cannot itself have been marked. Therefore the unmarked odd values above one are exactly the odd primes below n.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | `0` | `0` | No candidates. |
| Exclude 2 | `2` | `0` | Bound is strict. |
| First prime | `3` | `1` | Count 2 alone. |
| Exclude boundary prime | `11` | `4` | 11 itself is not counted. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Many prime classifications over one bounded integer range suggest factor reuse.

### 9.2 Problem-Solving Mental Model

Find the smallest factor any composite must have, then mark compounds in bulk.

### 9.3 Key Insight to Remember

The smallest prime factor of a composite reaches it from its p² marking sequence.

### 9.4 Common Mistakes and Pitfalls

Exclude one and the upper bound. Mark by 2p in an odd-only sieve.

### 9.5 Interviewer Expectations

Explain the p² optimization and harmonic-prime complexity.

### 9.6 Pattern Transfer

Count Primes can serve as the preprocessing step for problems needing factorization over a bounded range.

### 9.7 Memory Hook

Count 2, and cross out odd multiples from each prime's square.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log log n).** Initializing and scanning markers costs linear time. Sieving odd multiples of prime p costs O(n/p), and the sum of reciprocals of primes up to √n is O(log log n).

### 10.2 Space Complexity

**O(n) auxiliary.** The array stores one flag per odd candidate, about n/2 flags. **O(1) output.** Return a count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log log n) | Initializing and scanning markers costs linear time. Sieving odd multiples of prime p costs O(n/p), and the sum of reciprocals of primes up to √n is O(log log n). |
| Auxiliary Space | O(n) | The array stores one flag per odd candidate, about n/2 flags. |
| Output Space | O(1) | Return a count. |

## 11. Quick Revision Notes

- Pattern: odd-only sieve.
- Square cutoff and range bound are strict.
- Flag index is odd value divided by two.
- Bounds: O(n log log n) time, O(n) space.
- Hook: start crossing out at p².
- Time O(n log log n). Auxiliary space O(n).
- Count 2, and cross out odd multiples from each prime's square.

## 12. References

- [LeetCode 204 — Count Primes](https://leetcode.com/problems/count-primes/description/)
