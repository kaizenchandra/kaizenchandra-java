# LeetCode 67 — Add Binary

## 1. Problem Statement

Given two nonempty binary strings a and b, return their binary sum as a string. Use a normal representation without leading zeros other than the representation of zero itself. Neither input is changed.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 67 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Column addition; bit carry |
| Data Structures | String inputs and primitive character buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/add-binary/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"11","1"` | `"100"` | Binary 3 plus 1 is 4. |
| `"1010","1011"` | `"10101"` | Binary 10 plus 11 is 21. |

### Constraints

- Each length is between 1 and 10,000. Characters are 0 or 1.
- Inputs have no leading zeros except for the single character `"0"`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An output bit depends only on the two bits in its column and the carry from the less significant column.

### 2.2 Pattern Recognition

The inputs may be far too long for numeric conversion. Right-to-left column addition works directly on their strings.

### 2.3 Optimal Strategy

Use one cursor at each right end. Add their present digits to the carry, emit the low bit into a right-filled buffer, and carry the quotient by two.

### 2.4 Why This Approach?

Every column is processed once. Filling from the right eliminates the need to reverse a temporary builder afterward.

## 3. Interview Explanation

I’ll add the strings the same way I would do binary addition by hand. I start at the least significant end of each input. For a column, I take the two available digits and the carry from the previous column. The low bit of that sum becomes the output digit, and dividing by two gives the next carry. Once one input is exhausted, it contributes zero to the remaining columns. I can preallocate at most one extra digit and fill the buffer from right to left. I’ll keep going as long as either input has digits or there’s a carry. The resulting suffix is the answer, without any need to convert the input to an integer.

## 4. Step-by-Step Algorithm

1. Allocate one more slot than the larger length and set both input cursors and the write cursor to their final positions.
2. While a digit or carry remains, combine the current available digits and carry.
3. Write the low bit, compute the carry by shifting right, and decrement the corresponding cursors.
4. Return the filled suffix of the buffer as a string.

## 5. Optimal Java Solution

```java
class Solution {
    public String addBinary(String a, String b) {
        int i = a.length() - 1;
        int j = b.length() - 1;
        char[] buffer = new char[Math.max(a.length(), b.length()) + 1];
        int write = buffer.length - 1;
        int carry = 0;

        while (i >= 0 || j >= 0 || carry != 0) {
            int sum = carry;
            if (i >= 0) {
                sum += a.charAt(i--) - '0';
            }
            if (j >= 0) {
                sum += b.charAt(j--) - '0';
            }
            buffer[write--] = (char) ('0' + (sum & 1));
            carry = sum >>> 1;
        }
        return new String(buffer, write + 1, buffer.length - write - 1);
    }
}
```

### Code Explanation

Each column sum is between zero and three, so `sum & 1` extracts its result bit and `sum >>> 1` is the next carry. Only initialized positions are returned.

## 6. Detailed Dry Run

### 6.1 Input

`a="1010", b="1011"`.

### 6.2 Initial State

Both input indices are 3, write index 4, and carry zero.

### 6.3 Execution Trace

| Column from right | a bit,b bit | Incoming carry | Written bit | Outgoing carry |
| --- | --- | --- | --- | --- |
| 0 | 0,1 | 0 | 1 | 0 |
| 1 | 1,1 | 0 | 0 | 1 |
| 2 | 0,0 | 1 | 1 | 0 |
| 3 | 1,1 | 0 | 0 | 1 |
| 4 | —, — | 1 | 1 | 0 |

### 6.4 Final State and Output

Read the filled result from left to right as `"10101"`.

## 7. Correctness Reasoning

At each iteration, the written lower digits are exactly the sum modulo the corresponding power of two, and the carry is the overflow into the next column. Combining the next bits and splitting the result into remainder and quotient preserves this invariant. Missing digits are zero. The loop ends only after processing all bits and any final carry, so the filled suffix represents the complete sum. Since both inputs lack leading zero padding, the result begins with one unless the sum is zero.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both zero | `"0","0"` | `"0"` | Emit one zero. |
| Different lengths | `"1","1000"` | `"1001"` | Exhausted input acts as zero. |
| Chain carry | `"111","1"` | `"1000"` | Extra leading bit. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Long binary strings and required exactness rule out fixed-width numeric conversion.

### 9.2 Problem-Solving Mental Model

Track a single carry and handle exhausted input as an implicit zero digit.

### 9.3 Key Insight to Remember

Each output bit is the remainder when the column sum is divided by two.

### 9.4 Common Mistakes and Pitfalls

Stopping when either input ends drops unmatched high digits. Forgetting the carry in the loop condition can lose a leading one.

### 9.5 Interviewer Expectations

Explain buffer sizing, final carry, and how no unused leading slot enters the answer.

### 9.6 Pattern Transfer

LeetCode 2 — Add Two Numbers applies the same column-wise carry with base ten and linked lists.

### 9.7 Memory Hook

Add one column, write its low bit, carry the high bit.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(m+n) worst case.** Read each available input digit once and write at most max(m,n)+1 output digits.

### 10.2 Space Complexity

**O(max(m,n)) auxiliary.** The staging buffer holds at most one extra carry character. **Θ(max(m,n)) output.** The immutable output has the larger input length or one more.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(m+n) worst case | Read each available input digit once and write at most max(m,n)+1 output digits. |
| Auxiliary Space | O(max(m,n)) | The staging buffer holds at most one extra carry character. |
| Output Space | Θ(max(m,n)) | The immutable output has the larger input length or one more. |

## 11. Quick Revision Notes

- Pattern and state — right-to-left binary addition.
- Invariant — written low bits are final and carry enters the next column.
- Boundary — either input can finish before the other.
- Pitfall — preserve the final carry.
- Time Θ(m+n) worst case. Auxiliary space O(max(m,n)).
- Add one column, write its low bit, carry the high bit.

## 12. References

- [LeetCode 67 — Add Binary](https://leetcode.com/problems/add-binary/description/)
