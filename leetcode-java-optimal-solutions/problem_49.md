# LeetCode 49 — Group Anagrams

## 1. Problem Statement

Partition the input string occurrences into groups whose members are anagrams, meaning they have the same letter counts. Return all groups in any order. Equal or empty input strings also belong to groups and keep their multiplicity. The solution preserves the input array and returns references to its immutable strings.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 49 |
| Difficulty | Medium |
| Primary Pattern | Hashing and Frequency Counting |
| Supporting Patterns | Canonical signatures |
| Data Structures | HashMap, lists, and primitive count array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/group-anagrams/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["eat","tea","tan","ate","nat","bat"]` | `[["eat","tea","ate"],["tan","nat"],["bat"]]` | Each group has its own letter count vector. |
| `[""]` | `[[""]]` | The all-zero frequency vector represents the empty string. |

### Constraints

- `1 <= strs.length <= 10,000`, `0 <= strs[i].length() <= 100`.
- Only lowercase English letters appear. Counts fit in a char, and the alphabet has exactly 26 positions.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An anagram rearranges positions without changing any letter frequency. Therefore a vector of 26 counts determines the group, independently of the order in which letters occur.

### 2.2 Pattern Recognition

The request asks for equivalence classes and the equivalence can be expressed as a canonical key. The fixed alphabet lets the key be built directly with one count slot per letter.

### 2.3 Optimal Strategy

Reset and refill a reusable char counter for every word. Snapshot the counts as an immutable 26-code-unit string key. Append to the existing bucket for that key or create the bucket on first arrival.

### 2.4 Why This Approach?

The key records every letter, including absent ones, and needs no character sorting or decimal delimiters. Hash equality checks compare the whole vector encoded as a string.

## 3. Interview Explanation

Two words are anagrams if they have exactly the same count for each letter. Since the alphabet is fixed, I'll count the 26 lowercase letters for each word and use that vector as the grouping key. I can store the counts in a small character array because the words are short, then create a string snapshot whose positions represent the counts. That makes an immutable key and allows me to reuse the array on the next word. I'll put each original word into its corresponding map bucket and return the collected buckets. Duplicate words are appended separately. Each input character is counted once, and each word pays a fixed-size signature cost, giving expected linear work in the characters and words.

## 4. Step-by-Step Algorithm

1. Create a signature-to-group map and a reusable 26-slot counter.
2. For each word, clear the counts and increment the slot corresponding to each character.
3. Build a new string from the count array, look up or create the group for that key, and append the original word.
4. Return the map's group lists as a result list.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Solution {
    public List<List<String>> groupAnagrams(String[] strs) {
        Map<String, List<String>> groups = new HashMap<>();
        char[] counts = new char[26];

        for (String word : strs) {
            Arrays.fill(counts, (char) 0);
            for (int i = 0; i < word.length(); i++) {
                counts[word.charAt(i) - 'a']++;
            }

            // Positions encode letters, and each code unit stores one count.
            String signature = new String(counts);
            groups.computeIfAbsent(signature, key -> new ArrayList<>()).add(word);
        }
        return new ArrayList<>(groups.values());
    }
}
```

### Code Explanation

`new String(counts)` snapshots the current values, preventing later resets from mutating map keys. The keys are binary encodings of frequency vectors and need never be printed.

## 6. Detailed Dry Run

### 6.1 Input

`strs = ["eat","tea","tan","ate","nat","bat"]`.

### 6.2 Initial State

No groups yet. A new 26-slot count vector starts with all zeros.

### 6.3 Execution Trace

| Word | Nonzero signature counts | Operation | Group afterward |
| --- | --- | --- | --- |
| eat | a=1, e=1, t=1 | Create | `[eat]` |
| tea | a=1, e=1, t=1 | Append | `[eat,tea]` |
| tan | a=1, n=1, t=1 | Create | `[tan]` |
| ate | a=1, e=1, t=1 | Append | `[eat,tea,ate]` |
| nat | a=1, n=1, t=1 | Append | `[tan,nat]` |
| bat | a=1, b=1, t=1 | Create | `[bat]` |

### 6.4 Final State and Output

Three buckets hold the groups `[eat,tea,ate]`, `[tan,nat]`, and `[bat]`. Outer order can vary.

## 7. Correctness Reasoning

Two inputs can be rearranged into one another exactly when each letter count is identical. The encoding stores those counts in fixed positions and is injective on count vectors. After processing any prefix of words, each bucket therefore contains exactly the occurrences of its vector in that prefix. Inserting the next occurrence preserves the invariant, and returning all buckets completes the partition.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty words | `["",""]` | `[["",""]]` | Preserve multiplicity with the zero vector. |
| Repeated letters | `["aab","aba","abb"]` | `[["aab","aba"],["abb"]]` | Equal sets of letters may have different counts. |
| Duplicate words | `["aa","aa","b"]` | `[["aa","aa"],["b"]]` | A group is a list of occurrences. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for inputs that are equivalent under rearranging positions and a bounded alphabet that makes frequencies cheap to compute.

### 9.2 Problem-Solving Mental Model

Find a key that remains invariant under every allowed transformation and differs whenever two inputs are inequivalent.

### 9.3 Key Insight to Remember

An exact fixed-position count vector is a complete group identity.

### 9.4 Common Mistakes and Pitfalls

A set of letters loses multiplicity. Using a primitive array directly as a map key applies identity equality; resetting a mutable key would also corrupt grouping.

### 9.5 Interviewer Expectations

Explain the equivalence proof, key encoding, duplicate behavior, and expected hashing cost.

### 9.6 Pattern Transfer

Anagram detection compares two frequency vectors, while finding anagrams in a text maintains a changing vector across a sliding window.

### 9.7 Memory Hook

Count letters, freeze the vector, and group by the snapshot.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Expected O(L + wA).** L is total character count over w words, A = 26. Counting reads L characters. Clearing, storing and hashing each signature takes O(A), assuming well-distributed hashes and amortized table and list growth.

### 10.2 Space Complexity

**O(gA) auxiliary.** The map stores g distinct signatures and group references, with one reusable A-slot counter. Group member lists are counted with the output. **O(w + g) output.** The existing w strings are referenced in g output groups without copying their characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Expected O(L + wA) | L is total character count over w words, A = 26. Counting reads L characters. Clearing, storing and hashing each signature takes O(A), assuming well-distributed hashes and amortized table and list growth. |
| Auxiliary Space | O(gA) | The map stores g distinct signatures and group references, with one reusable A-slot counter. Group member lists are counted with the output. |
| Output Space | O(w + g) | The existing w strings are referenced in g output groups without copying their characters. |

## 11. Quick Revision Notes

- Pattern and state — canonical frequency keys in a hash map.
- Invariant — each input occurrence belongs to its vector's bucket.
- Boundary — the empty word maps to an all-zero key.
- Pitfall — use content equality and retain duplicate occurrences.
- Time Expected O(L + wA). Auxiliary space O(gA).
- Count letters, freeze the vector, and group by the snapshot.

## 12. References

- [LeetCode 49 — Group Anagrams](https://leetcode.com/problems/group-anagrams/description/)
- [Oracle Java 21 HashMap documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
