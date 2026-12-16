# LeetCode 953 — Verifying an Alien Dictionary

## 1. Problem Statement

Verify whether the words array is in nondecreasing lexicographic order under the provided alien alphabet. The alphabet lists all lowercase English letters in their alien order. A shorter word precedes a longer word when it is a proper prefix. Identical words are allowed, and inputs stay unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 953 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Lexicographic comparison, rank mapping |
| Data Structures | Primitive character ranks |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/verifying-an-alien-dictionary/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| words=["he","hello","leetcode"], order="hlabcdefgijkmnopqrstuvwxyz" | true | he is a prefix of hello and h ranks before l. |
| words=["apple","app"], order="abcdefghijklmnopqrstuvwxyz" | false | A longer word cannot precede its proper prefix. |

### Constraints

- 1 ≤ words.length ≤ 100 and 1 ≤ words[i].length ≤ 20.
- The alphabet order is a permutation of 26 lowercase English letters, and all word characters come from it.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The first different character decides lexical order. If there is no difference within the shorter length, only the lengths matter.

### 2.2 Pattern Recognition

A custom order calls for a rank lookup. To verify a globally sorted sequence, adjacent pair comparisons suffice by transitivity.

### 2.3 Optimal Strategy

Build an array mapping each character to its order index. Compare each adjacent word pair left to right. At the first mismatch use rank comparison. If the shared prefix exhausts one word, require the earlier word's length to be no larger.

### 2.4 Why This Approach?

Rank lookup avoids scanning the alphabet repeatedly, and early mismatch exit avoids examining irrelevant suffixes.

## 3. Interview Explanation

I would translate the alien alphabet into an array that maps each letter to its rank. Then I only need to check whether each adjacent pair of words is in the correct order. For a pair I scan corresponding characters until I find one that differs. The relative ranks of those two letters decide the pair immediately. If all characters in the shared length match, the shorter word must come first, so I check the lengths. Equal words are fine. If every adjacent pair passes, transitivity of lexicographic order means the whole list passes. This makes one pass over the alphabet and at most a constant number of inspections of each word's characters, with only the rank array as extra storage.

## 4. Step-by-Step Algorithm

1. Fill a rank array using the position of each letter in order.
2. For each adjacent pair, compare characters up to the shorter length.
3. On a mismatch, decide the pair from the two ranks.
4. If there is no mismatch, decide from the two lengths.
5. Return false on the first inverted pair, or true when all pass.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isAlienSorted(String[] words, String order) {
        int[] rank = new int[26];
        for (int i = 0; i < order.length(); i++) {
            rank[order.charAt(i) - 'a'] = i;
        }
        for (int i = 1; i < words.length; i++) {
            if (!inOrder(words[i - 1], words[i], rank)) {
                return false;
            }
        }
        return true;
    }

    private boolean inOrder(String first, String second, int[] rank) {
        int common = Math.min(first.length(), second.length());
        for (int i = 0; i < common; i++) {
            int left = first.charAt(i) - 'a';
            int right = second.charAt(i) - 'a';
            if (left != right) {
                return rank[left] < rank[right];
            }
        }
        return first.length() <= second.length();
    }
}
```

### Code Explanation

The comparison helper returns immediately on the first mismatch. The final length comparison is reached only when the entire shorter word matched.

## 6. Detailed Dry Run

### 6.1 Input

words=["he","hello","leetcode"], order="hlabcdefgijkmnopqrstuvwxyz".

### 6.2 Initial State

Rank h is 0, rank l is 1, and other ranks follow the remaining order.

### 6.3 Execution Trace

| Pair | First deciding evidence | Test | Result |
| --- | --- | --- | --- |
| he and hello | All two shared letters match | 2≤5 | In order |
| hello and leetcode | First letters h and l differ | rank 0<1 | In order |

### 6.4 Final State and Output

Return true after the two adjacent comparisons.

## 7. Correctness Reasoning

For words with a mismatch, lexicographic order is defined by their first mismatching characters, so the rank comparison is exact. If one word ends before a mismatch, the shorter must precede the longer, with equal lengths meaning equality. Thus the helper exactly implements the required ordering. If an adjacent inversion exists, the list fails. If all pairs are in order, transitivity places every earlier word no later than every later word, proving the returned boolean.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single word | ["x"], standard order | true | No adjacent pair. |
| Identical words | ["cat","cat"], standard order | true | Equality permitted. |
| Prefix inversion | ["apple","app"], standard order | false | Length decides the pair. |
| Custom ordering | ["z","a"], "zabcdefghijklmnopqrstuvwxy" | true | Ranking differs from natural alphabet order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for checking an ordering under a complete custom alphabet and the usual prefix convention.

### 9.2 Problem-Solving Mental Model

Separate character comparison from word comparison, then use adjacent transitivity.

### 9.3 Key Insight to Remember

After the first mismatch, later positions cannot affect order.

### 9.4 Common Mistakes and Pitfalls

Compare ranks rather than char codes, and reject the longer-first case when one word is a prefix.

### 9.5 Interviewer Expectations

Explain both comparison outcomes and why adjacency is enough.

### 9.6 Pattern Transfer

Rank-array lexicographic comparison also supports verification under other fixed permutations of an alphabet.

### 9.7 Memory Hook

Use the first differing rank, or the shorter prefix.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(T+A).** Build A=26 ranks, then compare adjacent words. Each word's characters are inspected at most in the two neighboring comparisons, with T total characters.

### 10.2 Space Complexity

**O(A) auxiliary.** One rank entry per alphabet letter. **O(1) output.** Return whether the word list is sorted.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(T+A) | Build A=26 ranks, then compare adjacent words. Each word's characters are inspected at most in the two neighboring comparisons, with T total characters. |
| Auxiliary Space | O(A) | One rank entry per alphabet letter. |
| Output Space | O(1) | Return whether the word list is sorted. |

## 11. Quick Revision Notes

- Pattern: rank lookup plus adjacent lexical checks.
- Resolve exact prefixes by length.
- Treat identical words as sorted.
- O(T+A) time, O(A) auxiliary space.
- Use the first differing rank, or the shorter prefix.

## 12. References

- [LeetCode 953 — Verifying an Alien Dictionary](https://leetcode.com/problems/verifying-an-alien-dictionary/description/)
