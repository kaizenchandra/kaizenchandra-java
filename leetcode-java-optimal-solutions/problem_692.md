# LeetCode 692 — Top K Frequent Words

## 1. Problem Statement

Given a list of lowercase words and an integer k, return the k distinct words that occur most often. Sort the result by descending count, breaking a tie by ascending lexicographic order. Return exactly k strings. The input array remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 692 |
| Difficulty | Medium |
| Primary Pattern | Trie |
| Supporting Patterns | Frequency bucketing, lexicographic DFS |
| Data Structures | 26-way trie, bucket lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/top-k-frequent-words/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| ["i","love","leetcode","i","love","coding"], k = 2 | ["i","love"] | Both occur twice and i precedes love. |
| ["ab","a","ab","a"], k = 2 | ["a","ab"] | The shorter prefix precedes its extension at equal frequency. |

### Constraints

- 1 ≤ words.length ≤ 500 and 1 ≤ words[i].length ≤ 10.
- All letters are lowercase English letters. 1 ≤ k ≤ the number of distinct input words.
- The alphabet and maximum depth are small, and every frequency lies between 1 and words.length.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Sorting by two keys can be decomposed into two ordered traversals. A trie traversed in alphabetic preorder lists each distinct word lexicographically, and an array of frequency buckets lets us visit larger counts first.

### 2.2 Pattern Recognition

The problem asks for ranking by both count and lexical order. Look for the two bounded domains here, the 26 possible next letters and n possible counts, which eliminate comparison sorting.

### 2.3 Optimal Strategy

Insert words into a trie and record their count and a reference to the original string at terminal nodes. Visit each terminal before its children, with children visited from a to z. Append each word to its count bucket. Sweep buckets from high to low and stop after emitting k words.

### 2.4 Why This Approach?

Every word is counted once per input occurrence but ranked once per distinct word. Bucket traversal keeps lexicographic ties in order with no comparator calls. The fixed alphabet trades a wider node for deterministic linear traversal in the total input characters.

## 3. Interview Explanation

I would separate the frequency ranking from the lexicographic tie break. I insert every word in a trie and count occurrences at its terminal node. Then I traverse the trie in lexicographic order, visiting a node's word before its children and visiting children from a through z. Each distinct word goes into the bucket indexed by its count. Since the trie traversal is ordered, words enter every bucket in the order I need for ties. Finally I scan the buckets from the highest frequency down and stop after collecting k words. The small fixed alphabet and maximum word length make the trie traversal predictable. Time is linear in the number of input characters plus the number of words, and the trie is the main memory cost.

## 4. Step-by-Step Algorithm

1. Initialize a trie root and insert each word one character at a time, creating absent child nodes.
2. At the terminal node, store a reference to the word and increment its count.
3. Prepare one bucket slot for each possible frequency and walk the trie in lexical preorder.
4. Append the terminal word to its bucket, allocating that bucket on its first use.
5. Visit bucket indices from n down to 1, appending in bucket order until k words are collected.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Solution {
    private static final class Node {
        private final Node[] children = new Node[26];
        private String word;
        private int count;
    }

    public List<String> topKFrequent(String[] words, int k) {
        Node root = new Node();
        for (String word : words) {
            Node node = root;
            for (int index = 0; index < word.length(); index++) {
                int letter = word.charAt(index) - 'a';
                if (node.children[letter] == null) {
                    node.children[letter] = new Node();
                }
                node = node.children[letter];
            }
            node.word = word;
            node.count++;
        }

        List<List<String>> buckets = new ArrayList<>(Collections.nCopies(words.length + 1, null));
        collect(root, buckets);
        List<String> result = new ArrayList<>(k);
        for (int count = words.length; count >= 1; count--) {
            List<String> bucket = buckets.get(count);
            if (bucket == null) {
                continue;
            }
            for (String word : bucket) {
                result.add(word);
                if (result.size() == k) {
                    return result;
                }
            }
        }
        return result;
    }

    private void collect(Node node, List<List<String>> buckets) {
        if (node.count > 0) {
            List<String> bucket = buckets.get(node.count);
            if (bucket == null) {
                bucket = new ArrayList<>();
                buckets.set(node.count, bucket);
            }
            bucket.add(node.word);
        }

        for (Node child : node.children) {
            if (child != null) {
                collect(child, buckets);
            }
        }
    }
}
```

### Code Explanation

A terminal word is represented by a nonzero count. The DFS handles it before children so shorter prefixes sort first. Child array indices define letter order and buckets preserve insertion order.

## 6. Detailed Dry Run

### 6.1 Input

words = ["i","love","leetcode","i","love","coding"], k = 2.

### 6.2 Initial State

The trie is empty. Each frequency slot is initially null. Insertions yield coding with count 1, i with count 2, leetcode with count 1, and love with count 2.

```mermaid
flowchart TD
    Root((root)) --> C["coding branch"]
    Root --> I["i: count 2"]
    Root --> L["l branch"]
    C --> Coding["coding: count 1"]
    L --> Leet["leetcode: count 1"]
    L --> Love["love: count 2"]
```

### 6.3 Execution Trace

| Terminal visit or output scan | Count | Bucket or answer after action |
| --- | --- | --- |
| coding | 1 | Bucket 1 = [coding] |
| i | 2 | Bucket 2 = [i] |
| leetcode | 1 | Bucket 1 = [coding,leetcode] |
| love | 2 | Bucket 2 = [i,love] |
| Indices 6 through 3 | Empty | Answer = [] |
| Bucket 2, first entry | 2 | Answer = [i] |
| Bucket 2, second entry | 2 | Answer = [i,love] |

### 6.4 Final State and Output

Return ["i","love"] after collecting k entries. The lower-frequency bucket is unnecessary.

## 7. Correctness Reasoning

Each word has a unique terminal trie node, so the stored count is its exact multiplicity. A preorder traversal that visits child letters in ascending order visits shorter prefixes before extensions and respects the first differing character between unrelated words. Thus all terminal words are visited lexicographically. A bucket receives exactly the distinct words of its frequency in that traversal order. Sequentially reading buckets in descending frequency therefore produces the specified order. Stopping at k returns precisely its first k entries.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One word | ["x"], k = 1 | ["x"] | Minimum input. |
| Repeated singleton | ["a","a","a"], k = 1 | ["a"] | One terminal represents all copies. |
| Prefix tie | ["ab","a","ab","a"], k = 2 | ["a","ab"] | Terminal precedes descendants. |
| Frequency before spelling | ["z","z","a"], k = 2 | ["z","a"] | Top frequency outranks lexical order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for lexical ties on a fixed alphabet and small integer frequency keys.

### 9.2 Problem-Solving Mental Model

Ask if either sort key can be obtained by traversal order. Use the trie to fix order within a frequency, then bucket by the primary frequency key.

### 9.3 Key Insight to Remember

Appending to each bucket in lexical order gives its correct tie order automatically.

### 9.4 Common Mistakes and Pitfalls

Use one entry per terminal regardless of multiplicity. Visit a terminal before recursing into its children. Scan frequency buckets downward.

### 9.5 Interviewer Expectations

Explain the two-key ordering, justify returning only k entries, and account for the trie's alphabet factor and stack depth.

### 9.6 Pattern Transfer

Frequency bucketing works for other bounded counts, and trie preorder provides ordered vocabulary enumeration. Combine them whenever the priority is a bounded weight followed by lexicographic order.

### 9.7 Memory Hook

Walk the words alphabetically, then read the counts backward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(S+n) worst case.** Insert S total characters across n words, visit at most S+1 nodes with 26 child slots each, and scan n frequency buckets. List insertions cost amortized constant time.

### 10.2 Space Complexity

**O(S+n) auxiliary.** Trie nodes use constant-size arrays, bucket storage is linear, and DFS depth is at most the longest word length. **O(k) output.** The returned list holds references to k existing strings.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(S+n) worst case | Insert S total characters across n words, visit at most S+1 nodes with 26 child slots each, and scan n frequency buckets. List insertions cost amortized constant time. |
| Auxiliary Space | O(S+n) | Trie nodes use constant-size arrays, bucket storage is linear, and DFS depth is at most the longest word length. |
| Output Space | O(k) | The returned list holds references to k existing strings. |

## 11. Quick Revision Notes

- Pattern: trie lexical traversal plus frequency buckets.
- Terminal counts represent distinct words and preserve original references.
- Prefix word comes before every longer word sharing that prefix.
- O(S+n) worst case time, O(S+n) auxiliary space.
- Walk the words alphabetically, then read the counts backward.

## 12. References

- [LeetCode 692 — Top K Frequent Words](https://leetcode.com/problems/top-k-frequent-words/description/)
