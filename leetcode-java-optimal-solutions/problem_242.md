# LeetCode 242 — Valid Anagram

## 1. Problem Statement

Return whether t is a rearrangement of s, with each letter occurring the same number of times in both strings. Repeated letters must retain their exact multiplicities. Neither string is modified.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 242 |
| Difficulty | Easy |
| Primary Pattern | Hashing and Frequency Counting |
| Supporting Patterns | Fixed-alphabet indexing |
| Data Structures | Primitive letter-count array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/valid-anagram/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"anagram", "nagaram"` | `true` | All letter counts agree. |
| `"rat", "car"` | `false` | The letter c has no matching copy. |

### Constraints

- Both lengths lie in `[1,50,000]`, and both strings consist of lowercase English letters.
- The Unicode follow-up extends the alphabet beyond the 26-letter domain used by the submission.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Reordering preserves the frequency vector. Count s and use each character in t to consume one still-available occurrence.

### 2.2 Pattern Recognition

“Anagram” is equivalent to multiset equality. A known 26-letter alphabet gives a small count array instead of the need to sort.

### 2.3 Optimal Strategy

Reject different lengths, populate the counts from s, then decrement a slot for each t character. Reject as soon as a slot turns negative.

### 2.4 Why This Approach?

A negative slot proves excessive demand for that letter. Equal lengths guarantee that if every demand was met, no unused occurrences remain.

## 3. Interview Explanation

I'll treat each word as a multiset of letters. If their lengths differ, they can't be rearrangements of each other, so I'll return false right away. Otherwise I count all the letters in the first word using a 26-element table. Then I read the second word and spend one available occurrence for each of its letters. If a count becomes negative, the second word has used a letter more often than it occurs in the first word. If I finish without a negative count, I must have spent exactly the first word's entire supply, because the lengths agree. The two passes take linear time and the count array is fixed size.

## 4. Step-by-Step Algorithm

1. Compare lengths and reject unequal inputs.
2. Allocate a table of 26 zeros and increment the matching slot for each character of s.
3. For each character of t, decrement its slot. If a count becomes negative, return false.
4. Return true after consuming all of t.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }
        int[] counts = new int[26];
        for (int i = 0; i < s.length(); i++) {
            counts[s.charAt(i) - 'a']++;
        }
        for (int i = 0; i < t.length(); i++) {
            if (--counts[t.charAt(i) - 'a'] < 0) {
                return false;
            }
        }
        return true;
    }
}
```

### Code Explanation

Subtracting `'a'` maps every valid character to a distinct slot. The equal-length gate makes a final scan of leftover counts unnecessary.

## 6. Detailed Dry Run

### 6.1 Input

`s = "aabbc", t = "bbaac"`.

### 6.2 Initial State

Counts for a, b, c are 2, 2, 1. All other counts are zero.

### 6.3 Execution Trace

| Consumed character | Slot before | Slot after | Remaining counts (a,b,c) |
| --- | --- | --- | --- |
| b | 2 | 1 | 2,1,1 |
| b | 1 | 0 | 2,0,1 |
| a | 2 | 1 | 1,0,1 |
| a | 1 | 0 | 0,0,1 |
| c | 1 | 0 | 0,0,0 |

### 6.4 Final State and Output

Return true because all occurrences were matched.

## 7. Correctness Reasoning

The count table begins with the frequencies of s. After each character of t it holds the number of original copies of every letter that have yet to be consumed, assuming no deficit. A negative count proves t needs an unavailable copy. If all counts stay nonnegative through the end, their sum is zero because the input lengths match. Every individual count is therefore zero, establishing equal multiplicities.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Same set, different counts | `"aab","abb"` | `false` | Multiplicity matters. |
| Different lengths | `"a","aa"` | `false` | Early rejection. |
| Singleton match | `"z","z"` | `true` | Upper letter index. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The predicate ignores character order and compares multiplicities.

### 9.2 Problem-Solving Mental Model

Ask which information survives any rearrangement. Compare that invariant for the two words.

### 9.3 Key Insight to Remember

One word supplies letter counts and the other consumes them.

### 9.4 Common Mistakes and Pitfalls

Comparing only the set of letters misses count mismatches. Applying the lowercase array indexing to arbitrary Unicode code points would violate the domain assumption.

### 9.5 Interviewer Expectations

Explain why equal lengths allow early failure without a final count scan. For the Unicode follow-up, discuss counting code points in a map with agreed text-normalization semantics.

### 9.6 Pattern Transfer

LeetCode 49 — Group Anagrams uses the same count vector as a group key.

### 9.7 Memory Hook

Count the supply, spend each occurrence.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case for equal lengths.** Count n characters from the first word and decrement up to n characters from the second. Unequal lengths return in O(1).

### 10.2 Space Complexity

**O(1) auxiliary.** One fixed 26-slot count array. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case for equal lengths | Count n characters from the first word and decrement up to n characters from the second. Unequal lengths return in O(1). |
| Auxiliary Space | O(1) | One fixed 26-slot count array. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern and state — fixed-alphabet frequency differences.
- Invariant — each slot represents unused copies from s.
- Boundary — strings of unequal length fail before scanning.
- Pitfall — check multiplicity rather than membership.
- Time O(n) worst case for equal lengths. Auxiliary space O(1).
- Count the supply, spend each occurrence.

## 12. References

- [LeetCode 242 — Valid Anagram](https://leetcode.com/problems/valid-anagram/description/)
