# LeetCode 415 — Add Strings

## 1. Problem Statement

Add two nonnegative numbers given as decimal strings and return their exact sum as a decimal string. Do not parse either full operand as an integer or use big-integer libraries. The result has no leading zero except for the string "0".

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 415 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Decimal arithmetic, carry |
| Data Structures | Character buffer and scalar indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/add-strings/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"11","123"` | `"134"` | Align at the units digit. |
| `"999","1"` | `"1000"` | Carry creates a new leading digit. |

### Constraints

- Both string lengths lie from 1 through 10,000. All characters are digits.
- Input has no leading zeros other than the string "0".

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Decimal addition works by column from the least significant digit, with at most one carry into the next column.

### 2.2 Pattern Recognition

String inputs can be too long for numeric conversion, but each pair of digits and the carry fit safely in int.

### 2.3 Optimal Strategy

Walk both strings backward. Use zero for exhausted operands, take the remainder of each column sum as its output digit, and keep the quotient as carry. Fill the result buffer from its end.

### 2.4 Why This Approach?

Backward writes avoid reversing a built string, and at most one extra result slot covers a final carry.

## 3. Interview Explanation

I would do ordinary column addition, starting at the last character of both strings. At each step I parse those individual digits by subtracting the character zero, treating an exhausted input as a zero digit. I add the digits and the carry from the previous column. The remainder modulo ten is the result digit, and the quotient is the next carry. Because the digits arrive least significant first, I fill a character array from the end toward the front. The buffer has one extra slot for a final carry, and I only return its written portion. This never needs a primitive integer large enough for an entire input. The scan is linear in the operand lengths and the output buffer is linear in the longer length.

## 4. Step-by-Step Algorithm

1. Initialize both input indices at their last digits and allocate max length plus one output slots.
2. While either input still has digits or carry is nonzero, add available digits to the carry.
3. Write the current digit at the next position from the right and update carry.
4. Return the written buffer suffix.

## 5. Optimal Java Solution

```java
class Solution {
    public String addStrings(String num1, String num2) {
        int left = num1.length() - 1;
        int right = num2.length() - 1;
        char[] result = new char[Math.max(num1.length(), num2.length()) + 1];
        int write = result.length;
        int carry = 0;
        while (left >= 0 || right >= 0 || carry != 0) {
            int sum = carry;
            if (left >= 0) {
                sum += num1.charAt(left--) - '0';
            }
            if (right >= 0) {
                sum += num2.charAt(right--) - '0';
            }
            result[--write] = (char) ('0' + sum % 10);
            carry = sum / 10;
        }
        return new String(result, write, result.length - write);
    }
}
```

### Code Explanation

Each sum is at most 19. `write` is the exclusive start boundary until decremented and assigned. Trimming by that boundary discards only unused buffer positions.

## 6. Detailed Dry Run

### 6.1 Input

`num1="95", num2="17"`.

### 6.2 Initial State

Both cursors start at index one. Carry is zero and there are three result slots.

### 6.3 Execution Trace

| Column | Input digits and old carry | Written digit | New carry |
| --- | --- | --- | --- |
| Units | 5+7+0 | 2 | 1 |
| Tens | 9+1+1 | 1 | 1 |
| Hundreds | 0+0+1 | 1 | 0 |

### 6.4 Final State and Output

Return `"112"`.

## 7. Correctness Reasoning

After each iteration the written suffix is exactly the normalized result for the processed least-significant columns. Carry stores the amount owed to the next column because dividing a column total by ten isolates its contribution to the next higher place. Processing every remaining column and any final carry yields the complete exact sum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both zero | `"0","0"` | `"0"` | Write one digit. |
| Unequal lengths | `"11","123"` | `"134"` | Treat missing high digits as zero. |
| Longest carry | `"999","1"` | `"1000"` | Keep the extra slot. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Numbers represented by long strings indicate a digit-local arithmetic algorithm.

### 9.2 Problem-Solving Mental Model

Treat each pair of aligned digits as a column and propagate just its carry.

### 9.3 Key Insight to Remember

The current digit is sum modulo ten and all higher impact is carried as sum divided by ten.

### 9.4 Common Mistakes and Pitfalls

Continue for a final carry, align from the right, and convert digits by subtracting '0'.

### 9.5 Interviewer Expectations

Explain exact integer safety without whole-string conversion.

### 9.6 Pattern Transfer

Add Two Numbers II (445) uses the same decimal carry with forward-order linked digits.

### 9.7 Memory Hook

Read from the right and write each digit backward into its final slot.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m+n).** Read the m and n digits from right to left and construct the resulting string once.

### 10.2 Space Complexity

**O(max(m,n)) auxiliary.** The temporary character buffer is proportional to the longer operand. **O(max(m,n)) output.** The returned string has at most max(m,n)+1 digits.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m+n) | Read the m and n digits from right to left and construct the resulting string once. |
| Auxiliary Space | O(max(m,n)) | The temporary character buffer is proportional to the longer operand. |
| Output Space | O(max(m,n)) | The returned string has at most max(m,n)+1 digits. |

## 11. Quick Revision Notes

- Pattern is digit-local addition with carry.
- An extra buffer slot covers overflow into a new leading digit.
- Time O(m+n). Auxiliary space O(max(m,n)).
- Read from the right and write each digit backward into its final slot.

## 12. References

- [LeetCode 415 — Add Strings](https://leetcode.com/problems/add-strings/description/)
