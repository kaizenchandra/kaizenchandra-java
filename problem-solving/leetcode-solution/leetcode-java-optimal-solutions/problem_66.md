# LeetCode 66 — Plus One

## 1. Problem Statement

Given the decimal digits of an integer in most-significant-first order, add one and return the resulting digit array. The inputs represent individual digits and do not have leading zeros. The solution modifies digits in place when it can and may allocate a longer result.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 66 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Decimal carry |
| Data Structures | Integer digit array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/plus-one/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3]` | `[1,2,4]` | Only the final digit changes. |
| `[9]` | `[1,0]` | Carry extends past the most significant digit. |

### Constraints

- There are 1 through 100 digits, each in `[0,9]`. The representation has no leading zero padding.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Adding one either increments a digit below nine or turns a nine into zero and propagates a carry one position left.

### 2.2 Pattern Recognition

The number can be larger than Java integer types and is already stored digit by digit. Process the carry directly from the least significant end.

### 2.3 Optimal Strategy

Walk backwards over trailing nines, zeroing them. At the first smaller digit, increment and return. If every digit was nine, create a new array with leading one and zeros after it.

### 2.4 Why This Approach?

Only the suffix affected by carry is visited. A new allocation is made only when the result needs an extra position.

## 3. Interview Explanation

I’ll apply decimal addition directly to the digits because the whole number may be too large for Java’s integer types. Starting at the right end, the carry is initially one. If a digit is less than nine, I can increase it and the carry stops, so the array is done. If it’s nine, adding one makes that digit zero and passes a carry to the next digit on its left. I’ll continue until the carry stops or I run out of digits. In that last case the original number consisted entirely of nines, so the answer is a one followed by just as many zeros. The work is bounded by the number of digits, with no extra storage unless the output grows.

## 4. Step-by-Step Algorithm

1. Scan the digit indices from the last toward the first.
2. If the current digit is less than nine, increment it and return the original array.
3. Otherwise replace it with zero and continue toward the left.
4. If all digits were processed, allocate an array one slot longer, set its first digit to one, and return it.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] plusOne(int[] digits) {
        for (int i = digits.length - 1; i >= 0; i--) {
            if (digits[i] < 9) {
                digits[i]++;
                return digits;
            }
            digits[i] = 0;
        }

        int[] result = new int[digits.length + 1];
        result[0] = 1;
        return result;
    }
}
```

### Code Explanation

The continuing loop implicitly represents carry one. The longer result relies on zero initialization for its trailing digits.

## 6. Detailed Dry Run

### 6.1 Input

`digits=[4,9,9]`.

### 6.2 Initial State

The carry is one at index 2.

### 6.3 Execution Trace

| Index | Prior digit | Update | Array after |
| --- | --- | --- | --- |
| 2 | 9 | Set zero and carry. | [4,9,0] |
| 1 | 9 | Set zero and carry. | [4,0,0] |
| 0 | 4 | Increment and finish. | [5,0,0] |

### 6.4 Final State and Output

Return `[5,0,0]`, representing 499+1.

## 7. Correctness Reasoning

At each visited position, the prior right-side digits already match the addition result and a carry of one remains. A nine changes to zero and passes that carry; a smaller digit increments and eliminates it, leaving all earlier digits unchanged. If the loop finishes, the original digits were all nine, all lower result positions are zero, and the carry becomes an additional leading one. Both termination cases therefore produce precisely the desired decimal representation.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Low digit | `[1,2,3]` | `[1,2,4]` | No propagation. |
| Trailing nines | `[4,9,9]` | `[5,0,0]` | Carry stops inside the array. |
| All nines | `[9,9]` | `[1,0,0]` | Output length grows. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Digits arrive in place-value order, and the operation changes the number by exactly one.

### 9.2 Problem-Solving Mental Model

Track whether a carry is still pending instead of building the entire numeric value.

### 9.3 Key Insight to Remember

Only the trailing nines and possibly the digit before them need changes.

### 9.4 Common Mistakes and Pitfalls

Increasing a nine in place leaves an invalid decimal digit. Forgetting the all-nine case drops the final carry.

### 9.5 Interviewer Expectations

Explain in-place termination and output allocation when the digit length grows.

### 9.6 Pattern Transfer

LeetCode 2 — Add Two Numbers uses the same carry rule on least-significant-first linked lists.

### 9.7 Memory Hook

Turn trailing nines into zeros, then stop on the first increment.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** At most n digits are visited and the all-nine case allocates an n+1 array. Best case is constant if the last digit is below nine.

### 10.2 Space Complexity

**O(1) auxiliary.** Carry is implicit in the direction of the scan. No separate scratch array is used. **O(n) new space only on overflow of the digit length output.** Otherwise the existing array is returned.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | At most n digits are visited and the all-nine case allocates an n+1 array. Best case is constant if the last digit is below nine. |
| Auxiliary Space | O(1) | Carry is implicit in the direction of the scan. No separate scratch array is used. |
| Output Space | O(n) new space only on overflow of the digit length | Otherwise the existing array is returned. |

## 11. Quick Revision Notes

- Pattern and state — backward decimal carry.
- Invariant — the processed suffix is final and carry one is pending.
- Boundary — all nines require a new leading digit.
- Pitfall — return immediately when the carry terminates.
- Time O(n) worst case. Auxiliary space O(1).
- Turn trailing nines into zeros, then stop on the first increment.

## 12. References

- [LeetCode 66 — Plus One](https://leetcode.com/problems/plus-one/description/)
