# LeetCode 13 — Roman to Integer

## 1. Problem Statement

Convert a valid Roman numeral to an integer. The symbols I, V, X, L, C, D, M represent 1, 5, 10, 50, 100, 500, 1000. Standard descending groups add their values. The permitted subtractive forms are IV, IX, XL, XC, CD, and CM. The input is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 13 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Right-to-left scan |
| Data Structures | String and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/roman-to-integer/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"MCMXCIV"` | `1994` | The groups are 1000, 900, 90, and 4. |
| `"III"` | `3` | All three symbols add. |

### Constraints

- `1 <= s.length() <= 15`.
- Only the seven Roman symbols appear, and the input encodes a valid number in `[1,3999]`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

In a valid numeral, a symbol's contribution is negative exactly when its immediate right neighbor is larger.

### 2.2 Pattern Recognition

The representation changes a symbol's contribution using an adjacent comparison. A right-to-left scan means the needed neighbor has already been decoded.

### 2.3 Optimal Strategy

Accumulate signed contributions while carrying the immediate right symbol's value, with zero for the missing neighbor.

### 2.4 Why This Approach?

Each symbol is decoded once and the local comparison recognizes every permitted subtractive pair on the guaranteed valid input.

## 3. Interview Explanation

I'll scan from the right so I can keep the value of the symbol immediately after my current symbol. A valid Roman numeral usually adds its symbols, but when a smaller symbol appears directly before a larger one, that smaller value is subtracted. That covers each of the six subtractive pairs. I add or subtract the current value based on its neighbor and then update the neighbor for the next step. I start with zero on the imaginary right edge, which makes the last symbol additive. This works from the valid-input guarantee and doesn't need a parser to check malformed numerals. Every character is visited once, and the only extra state is the neighbor and the total.

## 4. Step-by-Step Algorithm

1. Initialize the total and immediate right-neighbor value to zero.
2. From the last symbol to the first, obtain its numeric value.
3. Subtract it if smaller than the right neighbor, otherwise add it. Save its value for the next round.
4. Return the total.

## 5. Optimal Java Solution

```java
class Solution {
    public int romanToInt(String s) {
        int total = 0;
        int rightValue = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            int value = switch (s.charAt(i)) {
                case 'I' -> 1;
                case 'V' -> 5;
                case 'X' -> 10;
                case 'L' -> 50;
                case 'C' -> 100;
                case 'D' -> 500;
                case 'M' -> 1000;
                default -> throw new IllegalArgumentException("Invalid Roman symbol");
            };
            total += value < rightValue ? -value : value;
            rightValue = value;
        }
        return total;
    }
}
```

### Code Explanation

The switch covers all valid symbols. The saved value is the adjacent symbol, not the accumulated suffix or its greatest value.

## 6. Detailed Dry Run

### 6.1 Input

`s = "MCMXCIV"`.

### 6.2 Initial State

Total 0, right-neighbor value 0.

### 6.3 Execution Trace

| Symbol | Neighbor value | Contribution | New total |
| --- | --- | --- | --- |
| V | 0 | +5 | 5 |
| I | 5 | -1 | 4 |
| C | 1 | +100 | 104 |
| X | 100 | -10 | 94 |
| M | 10 | +1000 | 1094 |
| C | 1000 | -100 | 994 |
| M | 100 | +1000 | 1994 |

### 6.4 Final State and Output

The accumulated sum is 1994, including exactly the three subtractive contributions.

## 7. Correctness Reasoning

In the standard representation, the only upward adjacent transitions are inside permitted subtractive pairs. Each such pair's contribution is its high value minus its low value. All other symbols contribute positively. The scan applies those signs once to every symbol with the exact immediate-right value, so the final sum is the encoded value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single symbol | `"I"` | `1` | Missing right neighbor. |
| Equal values | `"III"` | `3` | Equality adds. |
| Upper limit | `"MMMCMXCIX"` | `3999` | Many adjacent groups and subtractive pairs. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Only a small symbol produces a subtraction, and only relative to the next larger symbol.

### 9.2 Problem-Solving Mental Model

Identify the minimal local context that determines the sign of a contribution.

### 9.3 Key Insight to Remember

Subtraction belongs to the smaller symbol immediately before the larger one.

### 9.4 Common Mistakes and Pitfalls

Subtracting on equality misreads repeats. Retaining a cumulative suffix value instead of the adjacent value changes the Roman rules.

### 9.5 Interviewer Expectations

State the validity assumption and derive the comparison rather than treating each of the six pairs as separate control flow.

### 9.6 Pattern Transfer

Lookahead conventions can also be handled by scanning in reverse when a token's interpretation depends on a following token.

### 9.7 Memory Hook

Look right to decide the symbol's sign.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Read n symbols once and use constant-time symbol decoding.

### 10.2 Space Complexity

**O(1) auxiliary.** Store the previous symbol value and running total. **O(1) output.** One integer is returned.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Read n symbols once and use constant-time symbol decoding. |
| Auxiliary Space | O(1) | Store the previous symbol value and running total. |
| Output Space | O(1) | One integer is returned. |

## 11. Quick Revision Notes

- Pattern and state — right-to-left arithmetic with one adjacent value.
- Invariant — the total contains correct signed contributions from the processed suffix.
- Boundary — equal symbols add.
- Pitfall — compare with the neighbor, never the accumulated total.
- Time O(n) worst case. Auxiliary space O(1).
- Look right to decide the symbol's sign.

## 12. References

- [LeetCode 13 — Roman to Integer](https://leetcode.com/problems/roman-to-integer/description/)
