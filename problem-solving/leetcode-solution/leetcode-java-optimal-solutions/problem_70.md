# LeetCode 70 — Climbing Stairs

## 1. Problem Statement

A staircase has n steps. Each move climbs exactly one or two steps. Return the number of distinct ordered sequences of moves that reach the top exactly. For example, moving one then two differs from moving two then one.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 70 |
| Difficulty | Easy |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Fibonacci recurrence; fast doubling |
| Data Structures | Integer and long scalars |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/climbing-stairs/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=2` | `2` | The sequences are `1+1` and `2`. |
| `n=3` | `3` | The sequences are `1+1+1`, `1+2`, and `2+1`. |

### Constraints

- `1 <= n <= 45`. The answer fits int. Intermediate consecutive Fibonacci values are kept in long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Split paths by their last jump. The count is the sum for one fewer step and two fewer steps. That is the Fibonacci recurrence with a one-index offset, and doubling identities let us compute the desired Fibonacci pair directly.

### 2.2 Pattern Recognition

Counting ordered jumps from a fixed move set yields disjoint predecessor classes. Here the two-term recurrence is exactly Fibonacci, so fast doubling can consume exponent-index bits.

### 2.3 Optimal Strategy

Define `ways(0)=1`, `ways(1)=1`, and `ways(i)=ways(i-1)+ways(i-2)`, giving `ways(n)=F(n+1)`. Process the bits of n+1 from high to low. Given `(F(k), F(k+1))`, compute the pair at 2k; if the next bit is one, advance that pair once.

### 2.4 Why This Approach?

Fast doubling keeps the natural recurrence as the correctness model while evaluating the needed index in logarithmic time and constant space.

## 3. Interview Explanation

I'll start with the last move. Every way to reach a stair ends with either a one-step move or a two-step move, so I add the number of ways to reach those predecessor stairs. With one empty route to zero and one route to stair one, this is Fibonacci shifted by one. Since I only need the final index, I'll use fast doubling. I keep consecutive values F of k and F of k plus one. Standard identities give me the consecutive pair at twice k. Reading the next bit tells me whether to use that pair or advance it once to twice k plus one. I repeat over the bits of n plus one, using long for arithmetic and returning the guaranteed in-range count.

## 4. Step-by-Step Algorithm

1. Set the target Fibonacci index to n+1 and initialize the pair to `(F(0),F(1)) = (0,1)`.
2. Walk the index bits from the highest set bit down to the lowest.
3. For the current pair a,b, compute `even = a*(2*b-a)` for F(2k) and `odd = a*a+b*b` for F(2k+1).
4. For a zero bit keep even,odd. For a one bit use odd,even+odd.
5. Return the first value of the final pair as int.

## 5. Optimal Java Solution

```java
class Solution {
    public int climbStairs(int n) {
        int index = n + 1;
        long a = 0;
        long b = 1;
        for (int bit = Integer.highestOneBit(index); bit != 0; bit >>>= 1) {
            long even = a * (2 * b - a);
            long odd = a * a + b * b;
            if ((index & bit) == 0) {
                a = even;
                b = odd;
            } else {
                a = odd;
                b = even + odd;
            }
        }
        return (int) a;
    }
}
```

### Code Explanation

`highestOneBit` selects the initial mask and an unsigned shift advances downward. When n is 45, the returned F(46) fits int, but its companion F(47) does not, so both accumulators stay long.

## 6. Detailed Dry Run

### 6.1 Input

`n = 5`, Fibonacci index 6, binary `110`.

### 6.2 Initial State

Processed prefix k=0 and pair `(0,1)`.

### 6.3 Execution Trace

| Bit | k before | Doubled pair | k after | Pair after |
| --- | --- | --- | --- | --- |
| 1 | 0 | (0,1) | 1 | (1,1) |
| 1 | 1 | (1,2) | 3 | (2,3) |
| 0 | 3 | (8,13) | 6 | (8,13) |

### 6.4 Final State and Output

The first value is F(6)=8, so there are eight ordered ways to climb five steps.

## 7. Correctness Reasoning

Every valid route reaches the final step from one of two disjoint predecessors. The base cases give the stated recurrence and its equivalence to F(n+1). The Fibonacci addition identity `F(p+q)=F(p-1)F(q)+F(p)F(q+1)` for p≥1 yields the formulas for F(2k) and F(2k+1); both formulas also hold at k=0. The loop starts at Fibonacci index zero. Reading a bit sends the binary prefix k to either 2k or 2k+1, and the update preserves the exact consecutive pair for that index. The full prefix is n+1, proving the returned value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| First stair | `1` | `1` | Fibonacci offset is F(2). |
| Small recurrence | `4` | `5` | Last-step classes contribute 3 and 2. |
| Largest input | `45` | `1836311903` | Companion computation requires long. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Routes are ordered, the final move has two choices, and the recurrence has Fibonacci base values after shifting.

### 9.2 Problem-Solving Mental Model

Derive the count from disjoint last moves, then ask whether a standard recurrence identity can jump directly to the target index.

### 9.3 Key Insight to Remember

The stair count is F(n+1), and the next index bit determines a doubled or doubled-plus-one pair.

### 9.4 Common Mistakes and Pitfalls

Using F(n) is off by one. Int arithmetic for the companion can overflow at the highest allowed index.

### 9.5 Interviewer Expectations

Derive the counting recurrence first and then explain the bit-by-bit pair invariant.

### 9.6 Pattern Transfer

Fast doubling applies to other tasks that reduce exactly to a Fibonacci index, while other fixed linear recurrences can use matrix exponentiation.

### 9.7 Memory Hook

Count by the last step, then double the Fibonacci index.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n + 1)) worst case.** Process each bit of Fibonacci index n+1 once using constant-time primitive arithmetic.

### 10.2 Space Complexity

**O(1) auxiliary.** The algorithm stores two consecutive Fibonacci values and temporary scalars. **O(1) output.** Return one count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(n + 1)) worst case | Process each bit of Fibonacci index n+1 once using constant-time primitive arithmetic. |
| Auxiliary Space | O(1) | The algorithm stores two consecutive Fibonacci values and temporary scalars. |
| Output Space | O(1) | Return one count. |

## 11. Quick Revision Notes

- Pattern and state — Fibonacci fast doubling on a consecutive pair.
- Invariant — the pair corresponds to the already scanned binary prefix.
- Boundary — an empty route is the single way to reach stair zero.
- Pitfall — retain long arithmetic for companion values.
- Time O(log(n + 1)) worst case. Auxiliary space O(1).
- Count by the last step, then double the Fibonacci index.

## 12. References

- [LeetCode 70 — Climbing Stairs](https://leetcode.com/problems/climbing-stairs/description/)
- [Fibonacci fast doubling identities](https://cp-algorithms.com/algebra/fibonacci-numbers.html)
