# LeetCode 30 — Substring with Concatenation of All Words

## 1. Problem Statement

Given a string s and an array of words of the same positive length, find every starting index of a contiguous substring formed by concatenating each word entry exactly once in some order. Duplicated words must appear with their required multiplicity. Return the indices in any order. The inputs remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 30 |
| Difficulty | Hard |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Aho-Corasick, multiset frequency counting |
| Data Structures | Primitive trie automaton, token IDs and counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/substring-with-concatenation-of-all-words/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| s = "barfoothefoobarman", words = ["foo","bar"] | [0,9] | The valid pieces are barfoo and foobar. |
| s = "aaaaaa", words = ["aa","aa"] | [0,2,1] | The start positions zero, one, and two are valid, and order is unrestricted. |

### Constraints

- 1 ≤ s.length ≤ 10,000, 1 ≤ words.length ≤ 5000, and 1 ≤ words[i].length ≤ 30.
- All words have equal length, and the text and words contain lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Within a promising substring, word boundaries are fixed by its starting index modulo word length. Once each possible word start is identified by a token ID, the problem becomes finding exact multisets in aligned windows.

### 2.2 Pattern Recognition

All words have the same width, so every dictionary match ending at a given position has the same start. A multi-pattern automaton can identify these matches in a single pass, and step-sized windows enforce the required ordering of boundaries.

### 2.3 Optimal Strategy

Build a trie with word counts stored at terminal states, complete its transitions with Aho-Corasick failure links, and label each text position with the matching word ID or zero. For each residue modulo word length, run a token window that resets at unknown tokens and shrinks when a count exceeds its limit. Emit any window containing exactly the number of supplied words.

### 2.4 Why This Approach?

Pre-tokenizing avoids repeatedly allocating, comparing, or hashing substrings. Within a residue, the window only removes tokens from its front, so both matching and multiset checking take linear work.

## 3. Interview Explanation

I would use the equal word length to align the search. Every possible starting position belongs to one of the alignments modulo that length. I first label each position with the dictionary word starting there, if any. An Aho-Corasick trie can do this in one scan; because all patterns have equal length, a match always corresponds to the current terminal state. Next I slide a window of token IDs through each alignment. If I see an unknown token, I clear the window. If I see too many copies of a valid token, I move the left edge until that count is allowed again. Once the window contains as many tokens as the dictionary entries, every count must match exactly. That gives all starts in linear time in the text and dictionary characters.

## 4. Step-by-Step Algorithm

1. Return an empty list if the concatenation length exceeds the text length.
2. Insert each dictionary word into the trie and increment its terminal state's required count.
3. Use BFS to fill failure links and missing transitions from the corresponding fallback state.
4. Scan the text in the automaton, recording each terminal ID at the start of its match.
5. For each residue modulo the word length, sweep text tokens in jumps of that length. Clear the current window at an unknown ID and remove leading tokens until every count is within its required multiplicity.
6. Append a start when the valid window spans exactly the required concatenation length. Clear remaining counters before switching residues.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    private static final int LETTERS = 26;

    public List<Integer> findSubstring(String s, String[] words) {
        List<Integer> result = new ArrayList<>();
        int width = words[0].length();
        int span = width * words.length;
        if (span > s.length()) {
            return result;
        }
        int[][] transition = new int[span + 1][LETTERS];
        int[] required = new int[span + 1];
        int states = 0;
        for (String word : words) {
            int state = 0;
            for (int i = 0; i < width; i++) {
                int letter = word.charAt(i) - 'a';
                if (transition[state][letter] == 0) {
                    transition[state][letter] = ++states;
                }
                state = transition[state][letter];
            }
            required[state]++;
        }
        completeTransitions(transition, states);

        int[] token = new int[s.length() - width + 1];
        int state = 0;
        for (int i = 0; i < s.length(); i++) {
            state = transition[state][s.charAt(i) - 'a'];
            if (required[state] > 0) {
                token[i - width + 1] = state;
            }
        }

        int[] used = new int[states + 1];
        for (int offset = 0; offset < width; offset++) {
            int left = offset;
            int right = offset;
            for (; right < token.length; right += width) {
                int id = token[right];
                if (id == 0) {
                    while (left < right) {
                        used[token[left]]--;
                        left += width;
                    }
                    left = right + width;
                    continue;
                }
                used[id]++;
                while (used[id] > required[id]) {
                    used[token[left]]--;
                    left += width;
                }
                if (right - left + width == span) {
                    result.add(left);
                }
            }
            while (left < right) {
                used[token[left]]--;
                left += width;
            }
        }
        return result;
    }

    private void completeTransitions(int[][] transition, int states) {
        int[] failure = new int[states + 1];
        int[] queue = new int[states];
        int head = 0;
        int tail = 0;
        for (int child : transition[0]) {
            if (child != 0) {
                queue[tail++] = child;
            }
        }
        while (head < tail) {
            int state = queue[head++];
            int[] fallback = transition[failure[state]];
            for (int letter = 0; letter < LETTERS; letter++) {
                int child = transition[state][letter];
                if (child == 0) {
                    transition[state][letter] = fallback[letter];
                } else {
                    failure[child] = fallback[letter];
                    queue[tail++] = child;
                }
            }
        }
    }
}
```

### Code Explanation

The automaton root and unknown token use ID zero, while each terminal is its own positive ID. Failure links target strictly shallower states, whose transitions are available in BFS order. Each removal decrements the associated primitive counter exactly once.

## 6. Detailed Dry Run

### 6.1 Input

s = "aaaaaa", words = ["aa","aa"].

### 6.2 Initial State

Only the word aa is terminal and its required count is two. Positions 0 through 4 all hold its token ID.

### 6.3 Execution Trace

| Residue | Added start | Left update | Window token count | Output after step |
| --- | --- | --- | --- | --- |
| 0 | 0 | None, left 0 | 1 | [] |
| 0 | 2 | None, left 0 | 2 | [0] |
| 0 | 4 | Count exceeds two, remove start 0 | 2 | [0,2] |
| 1 | 1 | Reset for new residue, left 1 | 1 | [0,2] |
| 1 | 3 | None, left 1 | 2 | [0,2,1] |

### 6.4 Final State and Output

Return [0,2,1]. The substring at each reported position contains exactly two copies of aa.

## 7. Correctness Reasoning

The completed automaton transitions maintain the longest suffix of the scanned text that is a trie prefix. Since all words have the same length L, the state is a terminal exactly when the current length-L suffix is a dictionary word, so tokenization is exact. For a residue, the current window has no missing token and its count of every word is at most required. An unknown token or an excess count permanently invalidates any earlier start whose window still includes that obstruction. The shrink therefore preserves every possible valid exact-length start. After contraction the counts are bounded and their sum equals the window's token count. Equality with the total required count forces equality of each component and certifies a match. Every valid substring belongs to a processed residue.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| String too short | "a", ["aa"] | [] | Reject before building the automaton. |
| Duplicate multiplicity | "aaaaaa", ["aa","aa"] | [0,2,1] | Handles overlap and different residues. |
| Reset on unknown | "barfoothefoobarman", ["foo","bar"] | [0,9] | Unknown token splits windows. |
| Missing duplicate | "wordgoodgoodgoodbestword", ["word","good","best","word"] | [] | Token set equality alone is insufficient. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for equal-length patterns, a required multiset, and substrings at every possible character start.

### 9.2 Problem-Solving Mental Model

Convert character-level matching to token IDs, then ask how many separate alignment scans are required.

### 9.3 Key Insight to Remember

If every count is within its limit and the aligned window has all required slots, every count equals its required count.

### 9.4 Common Mistakes and Pitfalls

Try every residue and reset counts between them. Handle duplicate words as repeated terminal counts, and do not construct token strings repeatedly.

### 9.5 Interviewer Expectations

Explain why equal pattern lengths make one automaton terminal enough and why shrinking cannot skip a valid window.

### 9.6 Pattern Transfer

Bulk tokenization followed by aligned multiset windows can also validate other fixed-width symbol streams against a bag of required tokens.

### 9.7 Memory Hook

Tokenize once, then slide by word width.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+T) worst case.** For n text characters and T total dictionary characters, build at most T+1 trie states with 26 transitions each. The automaton reads n characters once and the windows process each token position at most twice.

### 10.2 Space Complexity

**O(n+T) auxiliary.** Store the fixed-alphabet transition table, failure links, token IDs, and frequency arrays. When T>n the method exits before allocating these arrays. **O(z) output.** Return z starting indices, with z at most n.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n+T) worst case | For n text characters and T total dictionary characters, build at most T+1 trie states with 26 transitions each. The automaton reads n characters once and the windows process each token position at most twice. |
| Auxiliary Space | O(n+T) | Store the fixed-alphabet transition table, failure links, token IDs, and frequency arrays. When T>n the method exits before allocating these arrays. |
| Output Space | O(z) | Return z starting indices, with z at most n. |

## 11. Quick Revision Notes

- Pattern: Aho-Corasick plus aligned windows.
- Unknown tokens reset and excess tokens shrink the left edge.
- Exact span plus bounded counts certifies the multiset.
- O(n+T) worst case time, O(n+T) auxiliary space.
- Tokenize once, then slide by word width.

## 12. References

- [LeetCode 30 — Substring with Concatenation of All Words](https://leetcode.com/problems/substring-with-concatenation-of-all-words/description/)
