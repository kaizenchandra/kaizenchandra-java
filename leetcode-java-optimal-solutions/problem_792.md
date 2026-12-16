# LeetCode 792 — Number of Matching Subsequences

## 1. Problem Statement

Count the indices in words whose string is a subsequence of s. A subsequence preserves order but can skip any number of source characters. Equal words at different indices count separately. The supplied strings and array remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 792 |
| Difficulty | Medium |
| Primary Pattern | Bucketed Queues |
| Supporting Patterns | Greedy subsequence matching, direct addressing |
| Data Structures | Primitive bucket links and word cursors |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/number-of-matching-subsequences/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| s = "abcde", words = ["a","bb","acd","ace"] | 3 | All except bb can match in order. |
| s = "aa", words = ["aa","aa","aaa"] | 2 | Two word entries finish, while the longer one needs another a. |

### Constraints

- 1 ≤ s.length ≤ 50,000, 1 ≤ words.length ≤ 5000, and 1 ≤ words[i].length ≤ 50.
- All characters are lowercase English letters, so the waiting buckets have a fixed 26-character domain.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each word can be advanced greedily at the earliest occurrence of its next needed letter. Many active words wait for the same letter, and a source character only affects that one group.

### 2.2 Pattern Recognition

The problem asks the same subsequence question thousands of times on one string. Instead of scanning s separately for each query, keep active word cursors indexed by the next needed character.

### 2.3 Optimal Strategy

Initialize a linked bucket per letter using word indices. For each source character, detach its entire current bucket. Advance each detached word once, either count it as complete or add it to the bucket for its next character.

### 2.4 Why This Approach?

Processing only the detached snapshot prevents a word from consuming one source position twice. Intrusive links in an int array avoid per-character objects and keep the state proportional to the number of word entries.

## 3. Interview Explanation

I would process all the candidate words during one scan of the source. Each word keeps a cursor pointing to the next required letter. I group the word indices into twenty-six buckets by that letter. When I see a character in the source, I detach the current bucket for it and advance each of those words once. A finished word adds one to the count. Otherwise I put it into the bucket for its new required letter. Detaching first matters because a word may need the same letter again, and the current source position can only be used once. Matching the first available occurrence leaves as much source suffix as possible, so it never hurts a word's chances. Each cursor only moves forward, which bounds the total work by the source length plus the total word lengths.

## 4. Step-by-Step Algorithm

1. Initialize every bucket head to −1 and place each word index in its first-letter bucket.
2. For each source character, save its bucket head and reset the bucket to empty.
3. Follow the saved chain, saving each successor before changing that word's link.
4. Increment its cursor and count it if complete. Otherwise prepend it to its new next-letter bucket.
5. Return the number of completed word entries.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int numMatchingSubseq(String s, String[] words) {
        int[] head = new int[26];
        int[] next = new int[words.length];
        int[] cursor = new int[words.length];
        Arrays.fill(head, -1);
        for (int word = 0; word < words.length; word++) {
            int letter = words[word].charAt(0) - 'a';
            next[word] = head[letter];
            head[letter] = word;
        }

        int matches = 0;
        for (int i = 0; i < s.length(); i++) {
            int letter = s.charAt(i) - 'a';
            int word = head[letter];
            head[letter] = -1;
            while (word != -1) {
                int successor = next[word];
                String text = words[word];
                if (++cursor[word] == text.length()) {
                    matches++;
                } else {
                    int required = text.charAt(cursor[word]) - 'a';
                    next[word] = head[required];
                    head[required] = word;
                }
                word = successor;
            }
        }
        return matches;
    }
}
```

### Code Explanation

The next array links word indices within buckets. Each index is live in just one chain or has completed. Storing the detached successor before requeuing preserves the rest of the batch.

## 6. Detailed Dry Run

### 6.1 Input

s = "aba", words = ["aa","ab","ba","aaa"].

### 6.2 Initial State

Words 3, 1, and 0 are waiting for a in that chain order. Word 2 waits for b. All cursors are zero.

### 6.3 Execution Trace

| Source character | Detached word indices | Completed | Waiting after the step |
| --- | --- | --- | --- |
| a at 0 | [3,1,0] | None | a:[0,3], b:[1,2] |
| b at 1 | [1,2] | 1 | a:[2,0,3] |
| a at 2 | [2,0,3] | 2 and 0 | a:[3] |

### 6.4 Final State and Output

Return 3. The words aa, ab, and ba finish, and aaa remains one character short.

## 7. Correctness Reasoning

After a source prefix has been processed, each cursor is the maximum length of that word's prefix matchable in the source prefix. Initially all zero states are correct. A new source character can improve a cursor by at most one; it does so precisely when it equals the next required character. Processing the detached bucket implements exactly these transitions, even when the following required character is the same. Completed words remain matched and are counted once. Thus the final count is exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Repeated letter | "a" and ["aa"] | 0 | A position cannot be reused. |
| Duplicates | "aa" and ["aa","aa","aaa"] | 2 | Count identical entries separately. |
| No matches | "abc" and ["d","abz"] | 0 | Words may stay partially matched. |
| All match | "aba" and ["a","ab","ba"] | 3 | Different buckets converge. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for many queries on a common source and a small alphabet determining which states can advance.

### 9.2 Problem-Solving Mental Model

Ask what each word needs next and which subset of states a new source character could change.

### 9.3 Key Insight to Remember

Detach the bucket before advancing any cursor so each source character is consumed at most once per word.

### 9.4 Common Mistakes and Pitfalls

Save the next link before requeuing. Count input positions rather than unique text values.

### 9.5 Interviewer Expectations

Present the earliest-match invariant and account for the total number of word-character advances.

### 9.6 Pattern Transfer

Bucketed waiting states also work for updating independent matchers when each can progress only on its next required symbol.

### 9.7 Memory Hook

One source letter wakes only its waiting bucket.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+m+P).** Read n source characters and initialize m word entries. Each bucket removal consumes one character of a word, and at most P total word characters can be consumed.

### 10.2 Space Complexity

**O(m) auxiliary.** There is one next link and cursor per word, plus 26 bucket heads. **O(1) output.** Return the number of completed entries.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n+m+P) | Read n source characters and initialize m word entries. Each bucket removal consumes one character of a word, and at most P total word characters can be consumed. |
| Auxiliary Space | O(m) | There is one next link and cursor per word, plus 26 bucket heads. |
| Output Space | O(1) | Return the number of completed entries. |

## 11. Quick Revision Notes

- Pattern: bucket word cursors by their next character.
- Process a detached bucket snapshot to enforce subsequence order.
- Completed words never reenter a bucket.
- O(n+m+P) time, O(m) auxiliary space.
- One source letter wakes only its waiting bucket.

## 12. References

- [LeetCode 792 — Number of Matching Subsequences](https://leetcode.com/problems/number-of-matching-subsequences/description/)
