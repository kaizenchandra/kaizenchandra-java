# LeetCode 387 — First Unique Character in a String

## 1. Problem Statement

Return the zero-based index of the earliest character in s whose total frequency is exactly one. Return −1 if every character repeats. Preserve the input string.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 387 |
| Difficulty | Easy |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Ordered scan |
| Data Structures | String and primitive letter counts |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/first-unique-character-in-a-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"leetcode"` | 0 | l occurs once and appears first. |
| `"loveleetcode"` | 2 | v is the first unique letter in string order. |
| `"aabb"` | −1 | All characters repeat. |

### Constraints

- `1 <= s.length() <= 100,000`. The input is lowercase English.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Uniqueness is a global property, while “first” depends on encounter order. Count globally, then read positions in order.

### 2.2 Pattern Recognition

Lowercase input allows fixed-alphabet direct addressing, and the requested index requires a second ordered check.

### 2.3 Optimal Strategy

Build the frequency table in one scan and return the first index with count one in the next.

### 2.4 Why This Approach?

The fixed table removes hashing and the second pass can return immediately at the earliest qualifying character.

## 3. Interview Explanation

A character that looks unique when I first see it can repeat later, so I’ll make the first pass only about global frequencies. Since the string is lowercase English, I can store those counts in a 26-slot array. Then I run through the original string again from the beginning and look up each character’s final count. The first count of one identifies the first unique position. If none of the counts are one at their encountered indices, I return minus one. I don’t need to sort or store all positions, because the second scan preserves the required index order. The two scans are linear and the table size is constant.

## 4. Step-by-Step Algorithm

1. Count occurrences by character index.
2. Visit string positions from zero upward and return a position when its count is one.
3. Return −1 if the scan reaches the end.

## 5. Optimal Java Solution

```java
class Solution {
    public int firstUniqChar(String s) {
        int[] count = new int[26];
        for (int i = 0; i < s.length(); i++) {
            count[s.charAt(i) - 'a']++;
        }
        for (int i = 0; i < s.length(); i++) {
            if (count[s.charAt(i) - 'a'] == 1) {
                return i;
            }
        }
        return -1;
    }
}
```

### Code Explanation

Subtracting a maps each lowercase letter to its bucket. Iterating string positions rather than alphabet slots preserves the requested ordering.

## 6. Detailed Dry Run

### 6.1 Input

`s="loveleetcode"`.

### 6.2 Initial State

After counting, l=2, o=2, v=1 and e=4.

### 6.3 Execution Trace

| Position | Character | Total occurrences | Decision |
| --- | --- | --- | --- |
| 0 | l | 2 | Continue. |
| 1 | o | 2 | Continue. |
| 2 | v | 1 | Return 2. |

### 6.4 Final State and Output

Return 2, the first index with total count one.

## 7. Correctness Reasoning

The first scan records the exact number of occurrences of every letter. In the second scan a position qualifies if and only if its table entry is one. Since positions are visited in increasing order, returning the first qualifying position gives the earliest unique character. If the scan finds none, no index satisfies the condition.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One character | `"z"` | 0 | Always unique. |
| No unique | `"aabb"` | −1 | All buckets used have count at least two. |
| Unique later | `"aaebbc"` | 2 | String order controls the answer. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The result asks for global multiplicity and the earliest original position.

### 9.2 Problem-Solving Mental Model

Learn the final facts first, then inspect original order to pick a winner.

### 9.3 Key Insight to Remember

Count in any order, but select in input order.

### 9.4 Common Mistakes and Pitfalls

Returning the first letter bucket with count one orders by alphabet rather than index. Returning on the first occurrence during counting ignores later repeats.

### 9.5 Interviewer Expectations

Explain why two passes still take linear time and why a fixed table suffices.

### 9.6 Pattern Transfer

LeetCode 242 — Valid Anagram also reduces lowercase strings to exact frequency counts.

### 9.7 Memory Hook

Count everything, then find the first count of one.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Count n characters and check at most n indices once more.

### 10.2 Space Complexity

**O(1) auxiliary.** The lowercase alphabet needs 26 counts. **O(1) output.** Return one index or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Count n characters and check at most n indices once more. |
| Auxiliary Space | O(1) | The lowercase alphabet needs 26 counts. |
| Output Space | O(1) | Return one index or −1. |

## 11. Quick Revision Notes

- Pattern and state — global frequency table with ordered selection.
- Invariant — second-pass counts describe the complete input.
- Boundary — a single letter is always unique.
- Pitfall — use original position order.
- Time Θ(n) worst case. Auxiliary space O(1).
- Count everything, then find the first count of one.

## 12. References

- [LeetCode 387 — First Unique Character in a String](https://leetcode.com/problems/first-unique-character-in-a-string/description/)
