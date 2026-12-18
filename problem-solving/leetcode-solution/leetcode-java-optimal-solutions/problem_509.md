# LeetCode 509 — Fibonacci Number

## 1. Problem Statement

Return the nth Fibonacci number. The sequence begins with F(0)=0 and F(1)=1, then each later value is the sum of its two predecessors.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 509 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Fast doubling, bit traversal |
| Data Structures | Scalar pair of consecutive Fibonacci numbers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/fibonacci-number/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=4` | `3` | The sequence begins 0,1,1,2,3. |
| `n=0` | `0` | Use the specified base case. |

### Constraints

- `0 ≤ n ≤ 30`. The largest value reached in the maintained pair is F(31)=1,346,269, within int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A pair of consecutive Fibonacci values for index p determines the pair at 2p by doubling formulas. One extra step gives the pair at 2p+1.

### 2.2 Pattern Recognition

A linear recurrence can sometimes advance multiplicatively. Here processing n's binary prefixes reduces the number of state transitions to its bit length.

### 2.3 Optimal Strategy

Start with F(0), F(1). For a current pair a,b, compute F(2p) as `a(2b−a)` and F(2p+1) as `a²+b²`. Read bits of n from highest to lowest and choose the doubled pair or the next pair based on that bit.

### 2.4 Why This Approach?

For the bounded Java arithmetic, fast doubling uses logarithmically many operations and maintains constant scalar state.

## 3. Interview Explanation

I would keep two consecutive Fibonacci values, rather than evaluating the recursion tree. The doubling identities let me compute the Fibonacci pair at twice a known index using a few additions and multiplications. If I have F(p) and F(p+1), I can form F(2p) and F(2p+1). I read the requested index in binary. Each new bit doubles the prefix index and adds zero or one, so I either take the doubled pair or advance it once. Starting from index zero, this keeps the pair synchronized with the prefix I have read. Once all bits are processed, the first value is the requested number. The input is small enough that all products fit in int. Time is logarithmic in n and storage is constant.

## 4. Step-by-Step Algorithm

1. Initialize the pair at index zero and find the highest set bit of n.
2. For each bit down to the lowest, compute the pair at twice the current prefix index.
3. If the bit is zero, adopt that pair. Otherwise shift it forward one position using the recurrence.
4. Return the first component once all bits are consumed.

## 5. Optimal Java Solution

```java
class Solution {
    public int fib(int n) {
        int current = 0;
        int next = 1;
        for (int bit = Integer.highestOneBit(n); bit != 0; bit >>>= 1) {
            int even = current * (2 * next - current);
            int odd = current * current + next * next;
            if ((n & bit) == 0) {
                current = even;
                next = odd;
            } else {
                current = odd;
                next = even + odd;
            }
        }
        return current;
    }
}
```

### Code Explanation

For n zero, `highestOneBit` is zero and the loop never runs. Both doubling results and the combined successor are Fibonacci values in range. The square sum cannot overflow because its components are nonnegative and their sum is bounded.

## 6. Detailed Dry Run

### 6.1 Input

`n=6`, binary 110.

### 6.2 Initial State

Prefix index is zero and the pair is (0,1).

### 6.3 Execution Trace

| Bit | Index before | Doubled pair | New index | New pair |
| --- | --- | --- | --- | --- |
| 1 | 0 | (0,1) | 1 | (1,1) |
| 1 | 1 | (1,2) | 3 | (2,3) |
| 0 | 3 | (8,13) | 6 | (8,13) |

### 6.4 Final State and Output

Return 8, the first entry at prefix index 6.

## 7. Correctness Reasoning

The addition identity `F(p+q)=F(p)F(q+1)+F(p−1)F(q)` follows from the Fibonacci recurrence by induction on q for p≥1. Setting q=p yields `F(2p)=F(p)(2F(p+1)−F(p))`. Applying the identity at p+1 and q=p yields `F(2p+1)=F(p+1)²+F(p)²`. The formulas also hold directly for p=0. Each iteration appends the bit to the represented index, preserving that its two values are consecutive Fibonacci numbers at that index. Thus the returned first value is F(n).

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | `0` | `0` | Empty bit scan. |
| One | `1` | `1` | One odd transition. |
| Bound | `30` | `832040` | Largest valid result. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A recurrence with algebraic doubling identities supports processing an index by bits.

### 9.2 Problem-Solving Mental Model

Maintain a sufficient state to get both even- and odd-index progress from the same pair.

### 9.3 Key Insight to Remember

Appending a bit to the index means doubling and optionally advancing once.

### 9.4 Common Mistakes and Pitfalls

Read bits from most significant to least. Return F(n), not the maintained successor.

### 9.5 Interviewer Expectations

Derive or explain the doubling identities and verify zero and integer bounds.

### 9.6 Pattern Transfer

Pow(x, n) (50) uses the same binary-index principle, doubling progress via squaring.

### 9.7 Memory Hook

Double the Fibonacci pair, advancing once for a one bit.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n+1) + 1).** One fixed-width Java calculation per significant bit of n, plus constant initialization. This is word-operation complexity for the bounded input.

### 10.2 Space Complexity

**O(1) auxiliary.** The iterative doubling keeps two consecutive values and a few temporaries. **O(1) output.** Return a single integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(n+1) + 1) | One fixed-width Java calculation per significant bit of n, plus constant initialization. This is word-operation complexity for the bounded input. |
| Auxiliary Space | O(1) | The iterative doubling keeps two consecutive values and a few temporaries. |
| Output Space | O(1) | Return a single integer. |

## 11. Quick Revision Notes

- Pattern: fast doubling.
- Pair invariant: F(p), F(p+1) for the bit prefix p.
- Zero needs no iterations.
- Bounds: O(log(n+1)+1) time and O(1) space.
- Hook: read bits, double the index.
- Time O(log(n+1) + 1). Auxiliary space O(1).
- Double the Fibonacci pair, advancing once for a one bit.

## 12. References

- [LeetCode 509 — Fibonacci Number](https://leetcode.com/problems/fibonacci-number/description/)
