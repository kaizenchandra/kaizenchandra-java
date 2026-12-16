# LeetCode 389 — Find the Difference

## 1. Problem Statement

String t contains all characters of s in some order, plus one extra lowercase letter. Return that extra letter. The extra letter can be a duplicate of a letter already found in s.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 389 |
| Difficulty | Easy |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | XOR cancellation, commutativity |
| Data Structures | One integer accumulator |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-the-difference/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| s = "abcd", t = "edcba" | 'e' | The shared four letters cancel regardless of position. |
| s = "", t = "y" | 'y' | The only character in t is the added one. |

### Constraints

- 0 ≤ s.length ≤ 1000, t.length = s.length+1, and both inputs contain only lowercase English letters.
- The single extra character is guaranteed.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

XOR cancels two identical character codes and is insensitive to ordering. Across both strings all original character occurrences pair off, leaving the extra code.

### 2.2 Pattern Recognition

The input differs by one occurrence after reordering. XOR is suitable when order can be ignored and every unchanged occurrence can be paired.

### 2.3 Optimal Strategy

Initialize the accumulator with the final character of t, then XOR the corresponding prefix positions from both strings. Cast the final code to char.

### 2.4 Why This Approach?

The loop covers both strings fully without storing frequencies or searching for index correspondence. XOR works even when the added letter already appeared in s.

## 3. Interview Explanation

I would combine all the character codes using XOR. Every occurrence from the first string has a matching occurrence in the second string, and equal values XOR to zero. XOR is associative and commutative, so the shuffle has no effect on the reduction. After all corresponding occurrences cancel, the only value remaining is the added character code. I initialize the accumulator with the final character of t because it has one more position, then XOR both strings across the length of s. The final position need not be where the character was inserted, because the reduction processes all positions anyway. This also works when s is empty, and it uses linear time and constant workspace.

## 4. Step-by-Step Algorithm

1. Initialize the accumulator to the final character code of t.
2. For every index in s, XOR the codes from both strings at that index into the accumulator.
3. Cast the resulting code to char and return it.

## 5. Optimal Java Solution

```java
class Solution {
    public char findTheDifference(String s, String t) {
        int difference = t.charAt(t.length() - 1);
        for (int i = 0; i < s.length(); i++) {
            difference ^= s.charAt(i) ^ t.charAt(i);
        }
        return (char) difference;
    }
}
```

### Code Explanation

Java promotes char operands to int during XOR. The accumulator can safely be cast back because cancellation leaves the code of one promised lowercase character.

## 6. Detailed Dry Run

### 6.1 Input

s = "aab", t = "cbaa".

### 6.2 Initial State

The last t character is 'a' (97), so the initial accumulator is 97.

### 6.3 Execution Trace

| Index | Character codes from s and t | Accumulator before | Accumulator after |
| --- | --- | --- | --- |
| 0 | 97,99 | 97 | 99 |
| 1 | 97,98 | 99 | 96 |
| 2 | 98,97 | 96 | 99 |

### 6.4 Final State and Output

Return 'c', whose code is 99.

## 7. Correctness Reasoning

The initial value and the loop together XOR every character code from both inputs once. Reorder those operands into matching pairs by commutativity and associativity. Every original occurrence forms one equal pair, and x XOR x equals zero. XOR with zero changes nothing, leaving precisely the unmatched added code, which the return cast converts to its letter.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty original | "", "y" | 'y' | The loop is skipped. |
| Reuse an existing letter | "a", "aa" | 'a' | Cancellation is per occurrence. |
| Shuffled repeats | "aab", "cbaa" | 'c' | Indices need not match by value. |
| Extra at beginning | "abcd", "edcba" | 'e' | Initialization can use any t position consistently. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for one unmatched value with exact pairwise cancellation of all other occurrences.

### 9.2 Problem-Solving Mental Model

Forget positions and reason about the multiset union of both inputs.

### 9.3 Key Insight to Remember

The XOR of a multiset and one copy of itself is zero.

### 9.4 Common Mistakes and Pitfalls

Include all of t, preserve the promised character conversion, and avoid assuming the extra character appears at the final position.

### 9.5 Interviewer Expectations

Explain cancellation even when there are duplicates and no matching index order.

### 9.6 Pattern Transfer

The same reduction finds one unmatched identifier in streams whose other occurrences pair off.

### 9.7 Memory Hook

XOR both strings and keep what cannot pair.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+1).** Read n characters from s and n+1 from t.

### 10.2 Space Complexity

**O(1) auxiliary.** Maintain one XOR accumulator and a loop index. **O(1) output.** Return the added char.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+1) | Read n characters from s and n+1 from t. |
| Auxiliary Space | O(1) | Maintain one XOR accumulator and a loop index. |
| Output Space | O(1) | Return the added char. |

## 11. Quick Revision Notes

- Pattern: XOR cancellation across both strings.
- Include the extra t slot before the paired loop.
- The accumulator finishes as the added character code.
- Θ(n+1) time, O(1) auxiliary space.
- XOR both strings and keep what cannot pair.

## 12. References

- [LeetCode 389 — Find the Difference](https://leetcode.com/problems/find-the-difference/description/)
