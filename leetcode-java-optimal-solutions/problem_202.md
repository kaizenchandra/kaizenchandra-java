# LeetCode 202 — Happy Number

## 1. Problem Statement

Starting with a positive integer n, repeatedly replace it with the sum of the squares of its decimal digits. Return true when the sequence reaches 1. Return false when it cycles without reaching 1.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 202 |
| Difficulty | Easy |
| Primary Pattern | Fast and Slow Pointers |
| Supporting Patterns | Cycle detection; decimal digit arithmetic |
| Data Structures | Integer scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/happy-number/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=19` | `true` | 19→82→68→100→1. |
| `n=2` | `false` | The sequence loops after reaching 4. |

### Constraints

- `1 <= n <= 2^31-1`. There are at most ten input digits, which bounds any first digit-square sum by 810.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each positive integer has exactly one successor under the digit rule. Since states soon enter a finite range, they must eventually repeat. The state 1 repeats itself, so detecting which cycle is reached solves the problem.

### 2.2 Pattern Recognition

The problem explicitly mentions a cycle and supplies a deterministic successor without building a graph. Floyd's two speeds can detect repetition in constant space.

### 2.3 Optimal Strategy

Advance slow by one digit-square sum and fast by two until they coincide. Return true exactly when the collision value is 1.

### 2.4 Why This Approach?

Floyd detection avoids remembering every seen value. The bounded digit transformation ensures the process terminates quickly for every supported input.

## 3. Interview Explanation

I'll treat the digit-square sum as the next pointer of an implicit linked list. Reaching one is the same as entering the one-element cycle at one, because its successor is itself. For any positive int, after one digit sum the result is at most 810, so eventually a value must repeat. I'll run a slow pointer one transformation at a time and a fast pointer two at a time. Once both are in the cycle, the fast pointer gains one step per round and they must meet. If they meet at one, the input is happy. Otherwise they've met in a different cycle that won't reach one. I can compute each next value with remainder and division, using only scalar state.

## 4. Step-by-Step Algorithm

1. Initialize both pointers to the input.
2. Advance slow once and fast twice using the digit-square sum. Repeat until they agree.
3. In each digit sum, extract the last digit, add its square, and divide by ten until no digits remain.
4. Return whether the meeting value is 1.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isHappy(int n) {
        int slow = n;
        int fast = n;
        do {
            slow = digitSquareSum(slow);
            fast = digitSquareSum(digitSquareSum(fast));
        } while (slow != fast);
        return slow == 1;
    }

    private int digitSquareSum(int value) {
        int sum = 0;
        while (value != 0) {
            int digit = value % 10;
            sum += digit * digit;
            value /= 10;
        }
        return sum;
    }
}
```

### Code Explanation

A do-while forces progress before the equality check. Multiplying a single digit by itself and adding at most ten such terms is safe in int.

## 6. Detailed Dry Run

### 6.1 Input

`n = 19`.

### 6.2 Initial State

Slow and fast both start at 19.

### 6.3 Execution Trace

| Iteration | Slow after one step | Fast after two steps | Equal? |
| --- | --- | --- | --- |
| 1 | 82 | 68 | No |
| 2 | 68 | 1 | No |
| 3 | 100 | 1 | No |
| 4 | 1 | 1 | Yes |

### 6.4 Final State and Output

Return true because the collision is at the fixed point 1.

## 7. Correctness Reasoning

After the first transform the sequence lies in a finite set, and every state has exactly one successor. It must therefore have a cycle. Once both pointers enter, their relative offset changes by one modulo the cycle length per round, so they meet. A meeting at 1 means it was reached, and if the input reaches 1 the only reachable cycle is the singleton at 1. Meeting elsewhere implies a distinct cycle and therefore no later path to 1.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already happy | `1` | `true` | Both successors remain 1. |
| Unhappy cycle | `2` | `false` | Collision is outside 1. |
| Trailing zeros | `100` | `true` | Zero digits add zero and the remaining digit gives 1. |
| Large positive int | `2147483647` | `false` | Confirms safe digit extraction near the limit. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Each state has one next state and the question asks which eventual behavior occurs.

### 9.2 Problem-Solving Mental Model

Replace explicit links with a next-state function, then apply two-speed cycle detection.

### 9.3 Key Insight to Remember

Reaching 1 and entering the singleton cycle at 1 are equivalent.

### 9.4 Common Mistakes and Pitfalls

Checking equality before moving returns immediately at the start. Squaring the whole number instead of an individual digit changes the dynamics and can overflow.

### 9.5 Interviewer Expectations

Explain why a cycle is guaranteed and why a collision alone does not mean the number is happy.

### 9.6 Pattern Transfer

Floyd's technique applies to linked lists as well as any deterministic finite-state sequence with computable next steps.

### 9.7 Memory Hook

Follow the digit-square links at two speeds and check the meeting value.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(d) for d decimal digits under the verified int domain.** The first transforms cost O(d). Later states are bounded by 810, so the remaining digit work and cycle-detection visits are bounded independently of the original magnitude within this domain.

### 10.2 Space Complexity

**O(1) auxiliary.** Track two evolving values and the digit-square sum. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(d) for d decimal digits under the verified int domain | The first transforms cost O(d). Later states are bounded by 810, so the remaining digit work and cycle-detection visits are bounded independently of the original magnitude within this domain. |
| Auxiliary Space | O(1) | Track two evolving values and the digit-square sum. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern and state — Floyd slow and fast pointers on implicit successors.
- Invariant — both pointers follow the same deterministic sequence.
- Boundary — 1 is a fixed point.
- Pitfall — move before checking a collision.
- Time O(d) for d decimal digits under the verified int domain. Auxiliary space O(1).
- Follow the digit-square links at two speeds and check the meeting value.

## 12. References

- [LeetCode 202 — Happy Number](https://leetcode.com/problems/happy-number/description/)
