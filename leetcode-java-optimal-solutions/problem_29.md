# LeetCode 29 — Divide Two Integers

## 1. Problem Statement

Divide dividend by nonzero divisor without multiplication, division, or modulo operators. Truncate the quotient toward zero and clamp it to signed 32-bit limits if needed.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 29 |
| Difficulty | Medium |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Binary long division; widened magnitudes |
| Data Structures | Scalar long arithmetic |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/divide-two-integers/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `10,3` | 3 | The magnitude quotient leaves remainder 1. |
| `7,-3` | −2 | Truncation is toward zero. |

### Constraints

- Both operands may be any signed 32-bit int and the divisor is nonzero. Only MIN_VALUE divided by −1 can overflow the positive output range.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Test each power-of-two contribution to the quotient from highest to lowest. Shifting the divisor gives the corresponding amount of dividend that bit would consume.

### 2.2 Pattern Recognition

Without arithmetic division, binary long division can recover the result using magnitude comparison, subtraction, and shifts.

### 2.3 Optimal Strategy

Convert operands to positive long magnitudes. For each quotient bit from 31 down to zero, subtract the shifted divisor when it fits and set that bit. Apply the sign and clamp the positive overflow.

### 2.4 Why This Approach?

One test per quotient position handles both large and small answers predictably. A long represents the magnitude of MIN_VALUE and all tested shifted divisors.

## 3. Interview Explanation

I’ll handle the magnitude and sign separately. I widen the operands before taking their absolute values, so the magnitude of the smallest int still fits. Then I build the quotient from its highest bit down. To see whether a bit can be set, I shift the divisor by that bit’s position. If that amount is at most what remains of the dividend magnitude, I subtract it and set the bit. Working from high bits to low bits gives the greatest quotient magnitude that fits, which is exactly truncation toward zero once I apply the final sign. A positive result that exceeds the maximum int is clamped. This takes a fixed number of steps for int inputs.

## 4. Step-by-Step Algorithm

1. Compute the two long magnitudes and start with an empty result bitset.
2. For each shift from 31 to zero, compute the corresponding shifted divisor.
3. If it fits the remaining magnitude, subtract it and set that quotient bit.
4. Negate when the original signs differ. Clamp a positive out-of-range magnitude before narrowing.

## 5. Optimal Java Solution

```java
class Solution {
    public int divide(int dividend, int divisor) {
        long remaining = Math.abs((long) dividend);
        long unit = Math.abs((long) divisor);
        long quotient = 0;
        for (int bit = 31; bit >= 0; bit--) {
            long trial = unit << bit;
            if (remaining >= trial) {
                remaining -= trial;
                quotient |= 1L << bit;
            }
        }

        if ((dividend < 0) != (divisor < 0)) {
            return (int) -quotient;
        }
        return quotient > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) quotient;
    }
}
```

### Code Explanation

Widening happens before Math.abs. The largest trial is 2³¹ shifted by 31, or 2⁶², which still fits long.

## 6. Detailed Dry Run

### 6.1 Input

`dividend=43, divisor=-8`.

### 6.2 Initial State

Remainder 43, divisor magnitude 8, quotient magnitude zero.

### 6.3 Execution Trace

| Shift | Trial divisor | Decision | Remainder and quotient magnitude |
| --- | --- | --- | --- |
| 31 through 3 | At least 64 | Skip each | 43,0 |
| 2 | 32 | Subtract and set bit 2 | 11,4 |
| 1 | 16 | Skip | 11,4 |
| 0 | 8 | Subtract and set bit 0 | 3,5 |

### 6.4 Final State and Output

Return −5. The remaining magnitude 3 is less than the divisor magnitude.

## 7. Correctness Reasoning

Throughout the scan, original magnitude equals the value consumed by the selected bits plus the current remainder. Before testing a bit b, the remainder is less than the shifted divisor for bit b+1, because that trial was either skipped or subtracted once. Thus subtracting the current bit when it fits makes the remainder smaller than its trial and preserves the invariant. After bit zero, the remainder is less than the divisor, giving the floor of the nonnegative quotient. Applying the sign yields truncation toward zero, and the only nonrepresentable result is clamped.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Magnitude below divisor | `3,5` | 0 | No bits fit. |
| Positive overflow | `-2147483648,-1` | 2147483647 | Clamp before narrowing. |
| Exact negative minimum | `-2147483648,1` | −2147483648 | Valid without clamping. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The forbidden operators leave binary scaling and repeated subtraction as the permitted primitives.

### 9.2 Problem-Solving Mental Model

Ask whether each binary digit of the quotient can be afforded by the remaining dividend.

### 9.3 Key Insight to Remember

Subtracting a shifted divisor consumes exactly one quotient bit.

### 9.4 Common Mistakes and Pitfalls

Taking int absolute values first overflows at MIN_VALUE. Applying floor semantics after a negative sign would round the wrong way.

### 9.5 Interviewer Expectations

Explain the remainder invariant, shift bounds, and the asymmetric positive overflow case.

### 9.6 Pattern Transfer

LeetCode 50 — Pow(x, n) also decomposes a numerical operation into contributions from binary positions.

### 9.7 Memory Hook

Test the highest remaining quotient bit, then subtract when it fits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(w) worst case, O(1) for 32-bit operands.** Visit each of the w possible quotient bit positions once.

### 10.2 Space Complexity

**O(1) auxiliary.** Store magnitudes, remainder, and quotient bits. **O(1) output.** Return one signed int.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(w) worst case, O(1) for 32-bit operands | Visit each of the w possible quotient bit positions once. |
| Auxiliary Space | O(1) | Store magnitudes, remainder, and quotient bits. |
| Output Space | O(1) | Return one signed int. |

## 11. Quick Revision Notes

- Pattern — binary long division.
- Invariant — selected quotient bits plus remainder represent the original magnitude.
- Boundary — only the positive 2³¹ quotient needs clamping.
- Pitfall — widen before magnitude and shift calculations.
- Time O(w) worst case, O(1) for 32-bit operands. Auxiliary space O(1).
- Test the highest remaining quotient bit, then subtract when it fits.

## 12. References

- [LeetCode 29 — Divide Two Integers](https://leetcode.com/problems/divide-two-integers/description/)
