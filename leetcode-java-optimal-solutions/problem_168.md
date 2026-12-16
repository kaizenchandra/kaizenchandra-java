# LeetCode 168 — Excel Sheet Column Title

## 1. Problem Statement

Convert a positive Excel column number to its uppercase letter title. The single-letter sequence runs from A for 1 through Z for 26, then AA for 27, AB for 28, and so on.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 168 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Bijective base-26, reverse construction |
| Data Structures | StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/excel-sheet-column-title/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| columnNumber = 28 | "AB" | One full group precedes the final letter B. |
| columnNumber = 701 | "ZY" | The two letters encode 26·26+25. |

### Constraints

- 1 ≤ columnNumber ≤ 2³¹−1.
- There is no zero-valued letter. Values and intermediate quotient calculations fit int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Column names use digits 1 through 26. Subtracting one from a positive remaining index converts the final digit choice into a standard remainder from zero through 25.

### 2.2 Pattern Recognition

Repeated alphabet-sized groups and a one-based mapping indicate bijective base conversion. Division gives the remaining leading portion after each letter is extracted.

### 2.3 Optimal Strategy

While the remaining number is positive, decrement it, append the character A plus its remainder modulo 26, and divide it by 26. The extraction order is least significant first, so reverse the builder before returning.

### 2.4 Why This Approach?

The decrement resolves exact multiples of 26 uniformly, and each pass computes one necessary output digit.

## 3. Interview Explanation

I would view an Excel title as a base twenty-six representation with digit values one through twenty-six. Ordinary division and remainder give digits starting at zero, so before choosing each digit I subtract one from the remaining number. The resulting remainder between zero and twenty-five maps directly to A through Z. The quotient is the index represented by the letters to the left. That makes an exact multiple like twenty-six produce Z with no preceding digit. I repeat until the remaining quotient is zero. Because the first letter I find is the rightmost letter, I reverse the builder at the end. The work is proportional to the number of output letters.

## 4. Step-by-Step Algorithm

1. Create a builder for letters extracted from right to left.
2. While columnNumber is positive, subtract one.
3. Append A plus the remainder of the adjusted number modulo 26.
4. Replace the number with the adjusted quotient by 26.
5. Reverse the builder and return its string.

## 5. Optimal Java Solution

```java
class Solution {
    public String convertToTitle(int columnNumber) {
        StringBuilder reversed = new StringBuilder();
        while (columnNumber > 0) {
            columnNumber--;
            reversed.append((char) ('A' + columnNumber % 26));
            columnNumber /= 26;
        }
        return reversed.reverse().toString();
    }
}
```

### Code Explanation

After decrementing, both the remainder and quotient are nonnegative. The character cast is safe because the remainder can add at most 25 to A.

## 6. Detailed Dry Run

### 6.1 Input

columnNumber = 701.

### 6.2 Initial State

The remaining number is 701 and the builder is empty.

### 6.3 Execution Trace

| Number before | Adjusted number | Quotient | Remainder and letter | Builder |
| --- | --- | --- | --- | --- |
| 701 | 700 | 26 | 24 and Y | "Y" |
| 26 | 25 | 0 | 25 and Z | "YZ" |

### 6.4 Final State and Output

Reverse the builder to return "ZY", which encodes 26·26+25=701.

## 7. Correctness Reasoning

For any positive current value N, write N−1=26q+r, with 0≤r<26. Then N=26q+(r+1). The rightmost digit r+1 is in the required bijective digit set, and the rest represents q. This uniquely determines both parts. Repeating proves all extracted digits are correct down to the zero quotient. Reversing places them in the usual most-significant-first order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| First letter | 1 | "A" | Minimum positive value. |
| End of alphabet | 26 | "Z" | Exact multiple of the base. |
| Carry into next group | 27 | "AA" | First two-letter result. |
| Largest input | 2147483647 | "FXSHRXW" | All division and subtraction stay in bounds. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for an alphabet-sized positional code with the first symbol mapped to one.

### 9.2 Problem-Solving Mental Model

Translate a one-based final digit choice into the zero-based range required by modulo.

### 9.3 Key Insight to Remember

Decrement before each division because the digit set contains 26 and has no zero.

### 9.4 Common Mistakes and Pitfalls

Apply the decrement every time, including when the current value is divisible by 26. Reverse the extracted digits.

### 9.5 Interviewer Expectations

Derive N=26q+(r+1) and test the Z-to-AA boundary.

### 9.6 Pattern Transfer

The same adjustment works for any bijective positional system with symbols numbered from one through its base.

### 9.7 Memory Hook

Subtract one before taking the base-26 remainder.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(log₂₆(N+1)).** Each step emits one title letter and reduces the remaining column number by a factor of about 26.

### 10.2 Space Complexity

**O(log₂₆(N+1)) auxiliary.** The temporary builder stores the digits before converting them to the returned string. **O(log₂₆(N+1)) output.** The result contains one letter per bijective digit.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(log₂₆(N+1)) | Each step emits one title letter and reduces the remaining column number by a factor of about 26. |
| Auxiliary Space | O(log₂₆(N+1)) | The temporary builder stores the digits before converting them to the returned string. |
| Output Space | O(log₂₆(N+1)) | The result contains one letter per bijective digit. |

## 11. Quick Revision Notes

- Pattern: bijective base conversion.
- Extract rightmost letters by decrement, remainder and quotient.
- Reverse once to form the title.
- Θ(log₂₆(N+1)) time, O(log₂₆(N+1)) auxiliary space.
- Subtract one before taking the base-26 remainder.

## 12. References

- [LeetCode 168 — Excel Sheet Column Title](https://leetcode.com/problems/excel-sheet-column-title/description/)
