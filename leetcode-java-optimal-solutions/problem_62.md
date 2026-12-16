# LeetCode 62 — Unique Paths

## 1. Problem Statement

A robot starts at the upper-left cell of an m by n grid. It may move one cell right or down. Return the number of different move sequences that reach the lower-right cell.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 62 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Combinatorics; binomial coefficient |
| Data Structures | Scalar integral state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/unique-paths/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `m=3, n=2` | 3 | The single right move can occupy any of three positions. |
| `m=3, n=7` | 28 | Choose positions for two down moves among eight moves. |

### Constraints

- `1 <= m,n <= 100`. The answer is guaranteed to be at most `2*10^9`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every valid path has exactly m−1 down moves and n−1 right moves. Choosing the slots assigned to one move type uniquely specifies the path.

### 2.2 Pattern Recognition

An obstacle-free rectangular grid and unrestricted ordering of fixed move counts point to a binomial coefficient.

### 2.3 Optimal Strategy

Compute `C(d+r, min(d,r))` with the multiplicative recurrence. Multiply before each exact division, widening arithmetic to long.

### 2.4 Why This Approach?

This calculates the count using only the smaller move dimension and no full grid table. Intermediate binomial coefficients and products stay bounded by the final-result guarantee and move count.

## 3. Interview Explanation

Every path from the upper-left to the lower-right uses the same number of down and right steps. What changes is their order. If I pick which move positions are down, all other positions are right, so the answer is a binomial coefficient. I choose the smaller of the two move categories to reduce the number of iterations. To compute the coefficient exactly, I build a sequence of smaller binomial values, multiplying by one new numerator term and dividing by the next denominator each time. I use long before the division because a temporary product can exceed int. A single-row or single-column grid chooses zero slots and naturally has one path. The method uses constant space.

## 4. Step-by-Step Algorithm

1. Compute the total number of moves and the smaller move count.
2. Initialize the accumulation to one.
3. For i from 1 to the smaller count, multiply by total minus the smaller count plus i, then divide by i.
4. Return the final coefficient as int.

## 5. Optimal Java Solution

```java
class Solution {
    public int uniquePaths(int m, int n) {
        int total = m + n - 2;
        int chosen = Math.min(m - 1, n - 1);
        long paths = 1;
        for (int i = 1; i <= chosen; i++) {
            paths = paths * (total - chosen + i) / i;
        }
        return (int) paths;
    }
}
```

### Code Explanation

At iteration i, the accumulated coefficient becomes `C(total-chosen+i,i)`. Its division is exact, and the pre-division product fits long under the bound.

## 6. Detailed Dry Run

### 6.1 Input

`m=4, n=5`.

### 6.2 Initial State

Down moves 3, right moves 4, total 7, chosen 3, paths 1.

### 6.3 Execution Trace

| i | Factor | Before division | New paths |
| --- | --- | --- | --- |
| 1 | 5 | 5 | 5 |
| 2 | 6 | 30 | 15 |
| 3 | 7 | 105 | 35 |

### 6.4 Final State and Output

Return 35, the number of ways to select three down positions among seven moves.

## 7. Correctness Reasoning

There is a bijection between paths and choices of down slots, since any ordering of the required right and down moves stays within the grid and ends at the correct cell. Symmetry lets us choose either class. For a fixed base `total-chosen`, the identity `C(base+i,i)=C(base+i−1,i−1)*(base+i)/i` follows from the factorial definition. Beginning with the coefficient for i=0, each exact update produces the next one, ending at the required coefficient.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single cell | `1,1` | 1 | One empty path. |
| Single row | `1,100` | 1 | All moves are right. |
| Larger result | `17,18` | 1166803110 | Tests widened multiplication. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

There are no obstacles and moves are only right and down, fixing how many of each are used.

### 9.2 Problem-Solving Mental Model

Count move sequences rather than visiting grid states.

### 9.3 Key Insight to Remember

A choice of positions for one move type uniquely determines the other.

### 9.4 Common Mistakes and Pitfalls

Dividing the numerator factor before multiplying can truncate a rational intermediate. Computing whole factorials can overflow despite a small final result.

### 9.5 Interviewer Expectations

Derive the binomial count and explain why intermediate arithmetic is exact and safe.

### 9.6 Pattern Transfer

Pascal's triangle entries from LeetCode 118 count the same binomial choices.

### 9.7 Memory Hook

Choose the slots for the less frequent direction.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(min(m,n)) worst case.** Count the smaller of the two move categories using one multiplicative update per chosen move.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep the move count, loop index, and a long accumulator. **O(1) output.** Return one path count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(min(m,n)) worst case | Count the smaller of the two move categories using one multiplicative update per chosen move. |
| Auxiliary Space | O(1) | Keep the move count, loop index, and a long accumulator. |
| Output Space | O(1) | Return one path count. |

## 11. Quick Revision Notes

- Pattern and state — exact multiplicative binomial coefficient.
- Invariant — the accumulator is an integer coefficient for i chosen slots.
- Boundary — a one-dimensional grid has one path.
- Pitfall — multiply in long before the exact division.
- Time O(min(m,n)) worst case. Auxiliary space O(1).
- Choose the slots for the less frequent direction.

## 12. References

- [LeetCode 62 — Unique Paths](https://leetcode.com/problems/unique-paths/description/)
