# LeetCode 345 — Reverse Vowels of a String

## 1. Problem Statement

Reverse the sequence of vowels in a string while leaving every nonvowel at its original index. Both uppercase and lowercase forms of a, e, i, o, and u count as vowels, and characters keep their original case as they move.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 345 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Character classification |
| Data Structures | Mutable character buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-vowels-of-a-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"IceCreAm"` | `"AceCreIm"` | The vowel sequence I,e,e,A is reversed. |
| `"a- E"` | `"E- a"` | Dash and space stay fixed. |

### Constraints

- `1 ≤ s.length ≤ 300,000`; all input characters are printable ASCII.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The first remaining vowel must exchange with the last remaining vowel. Locating each from its nearest end gives direct access to this pair.

### 2.2 Pattern Recognition

A reversal of selected elements with all other positions fixed suggests two directional pointers and a membership test.

### 2.3 Optimal Strategy

Copy the string to a character array. Move left and right to the next vowels inside the unresolved interval. Swap the pair and move the boundaries inward until they meet.

### 2.4 Why This Approach?

Each position is considered at most a constant number of times. No separate list of vowel positions is needed.

## 3. Interview Explanation

I would use two pointers over a character array because the string itself is immutable. The left pointer searches forward for the first vowel that has not been placed yet, and the right pointer searches backward for the last one. All intervening nonvowels can be skipped because they stay at their indices. Once I find both vowels, I swap their actual characters, including case, and move both pointers inward. At that point those two vowel positions have their final values. If the pointers meet, there is at most one remaining vowel and it can stay where it is. I construct a string from the array at the end. Time is linear, and the mutable copy and returned string each take linear space.

## 4. Step-by-Step Algorithm

1. Copy the input to a char array and set both endpoints.
2. Move the left endpoint right while it is a nonvowel and remains below right.
3. Move the right endpoint left while it is a nonvowel and remains above left.
4. If two distinct positions remain, swap them and move both inward.
5. Return a String from the array.

## 5. Optimal Java Solution

```java
class Solution {
    private static final String VOWELS = "aeiouAEIOU";

    public String reverseVowels(String s) {
        char[] letters = s.toCharArray();
        int left = 0;
        int right = letters.length - 1;
        while (left < right) {
            while (left < right && VOWELS.indexOf(letters[left]) < 0) {
                left++;
            }
            while (left < right && VOWELS.indexOf(letters[right]) < 0) {
                right--;
            }
            if (left < right) {
                char first = letters[left];
                letters[left++] = letters[right];
                letters[right--] = first;
            }
        }
        return new String(letters);
    }
}
```

### Code Explanation

The fixed ten-character membership string checks vowels by exact character value. Gating both scans with left < right avoids swapping crossed positions.

## 6. Detailed Dry Run

### 6.1 Input

`"aBecO!"`.

### 6.2 Initial State

The endpoints are 0 and 5. The vowel sequence is a,e,O.

### 6.3 Execution Trace

| Endpoints before search | Vowel positions found | Action | Buffer |
| --- | --- | --- | --- |
| 0,5 | 0,4 | Swap a and O | OBeca! |
| 1,3 | Meet at 2 after skipping B and c | No swap | OBeca! |

### 6.4 Final State and Output

Return `"OBeca!"`. The middle vowel remains at index 2.

## 7. Correctness Reasoning

A swap exchanges the first and last unplaced vowels, which are exactly each other's destinations under reversal. Skipped nonvowels are never written. Each iteration fixes two positions or stops with at most one unplaced vowel, completing the reversal.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No vowels | `"rhythm!"` | `"rhythm!"` | Every position skipped. |
| Mixed case | `"a- E"` | `"E- a"` | Case moves with the character. |
| One vowel | `"xUx"` | `"xUx"` | Center stays. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

“Reverse only” indicates a pairwise swap after skipping inactive positions.

### 9.2 Problem-Solving Mental Model

Define which positions are eligible and establish an invariant for the cells outside the remaining interval.

### 9.3 Key Insight to Remember

Swap vowel characters without moving their surrounding consonants.

### 9.4 Common Mistakes and Pitfalls

Include uppercase vowels and avoid using case normalization on the output.

### 9.5 Interviewer Expectations

Explain why pointer movement is linear even though the scans are nested.

### 9.6 Pattern Transfer

Reverse String (344) uses the same endpoint swaps with every index eligible.

### 9.7 Memory Hook

Skip nonvowels from both ends, then swap.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each cursor moves inward at most n times; copying the string and constructing the result are linear.

### 10.2 Space Complexity

**O(n) auxiliary.** A character array serves as the mutable working buffer. **O(n) output.** Return a string of n characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each cursor moves inward at most n times; copying the string and constructing the result are linear. |
| Auxiliary Space | O(n) | A character array serves as the mutable working buffer. |
| Output Space | O(n) | Return a string of n characters. |

## 11. Quick Revision Notes

- Pattern is filtered two-pointer reversal.
- Character case moves with each vowel.
- Time O(n). Auxiliary space O(n).
- Skip nonvowels from both ends, then swap.

## 12. References

- [LeetCode 345 — Reverse Vowels of a String](https://leetcode.com/problems/reverse-vowels-of-a-string/description/)
